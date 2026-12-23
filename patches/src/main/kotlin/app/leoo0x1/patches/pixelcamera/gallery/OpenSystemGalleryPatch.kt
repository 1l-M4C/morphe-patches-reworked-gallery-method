package app.leoo0x1.patches.pixelcamera.gallery

import app.leoo0x1.patches.pixelcamera.shared.Constants.COMPATIBILITY_PIXEL_CAMERA
import app.leoo0x1.patches.pixelcamera.shared.mutableMethod
import app.leoo0x1.patches.pixelcamera.shared.implementationOrThrow
import app.leoo0x1.patches.pixelcamera.shared.ensureRegisters
import app.leoo0x1.patches.pixelcamera.shared.replaceConstString
import app.leoo0x1.patches.pixelcamera.shared.stubReturnValue
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Keeps Pixel Camera's original review flow (including the selected media URI and
 * filmstrip transition), but removes the hard dependency on Google Photos.
 *
 * The camera's review-intent factory has a proprietary Photos/Mars mode and pins the
 * intent to the Photos package. We force the standard Android REVIEW actions and remove
 * the package pin. Manifest queries make handlers for those standard actions visible to
 * resolveActivity() on Android 11+.
 *
 * The small thz compatibility shim makes the existing Photos availability checks pass
 * without requiring Photos: it reads Pixel Camera's own PackageInfo for the version
 * comparison, reports the review handler as enabled, and reports it as not suspended.
 */
@Suppress("unused")
val openSystemGalleryPatch = patch(
    name = "Open gallery instead of Google Photos",
    description = "Preserves Pixel Camera's selected-photo URI and thumbnail transition, " +
        "but removes the Google Photos-only restriction. Uses Android's standard REVIEW " +
        "and REVIEW_SECURE actions so any installed gallery that supports those actions " +
        "can handle the photo; no gallery package is hardcoded."
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA)

    execute {
        // fvt.dc(boolean, boolean, boolean, long[]): force Android's standard review
        // actions instead of the proprietary Google Photos Mars review actions.
        val reviewIntentFactory = mutableMethod("Lfvt;", "dc", "Z", "Z", "Z", "[J")
        reviewIntentFactory.addInstructions(0, "const/4 p1, 0x0")

        // Remove Intent.setPackage("com.google.android.apps.photos") while retaining
        // the intent action, secure-review extras, flags and returned Intent.
        val instructions = reviewIntentFactory.implementationOrThrow.instructions
        val packageRestrictionIndex = instructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == "Landroid/content/Intent;" &&
                reference.name == "setPackage"
        }
        if (packageRestrictionIndex < 0) {
            throw PatchException("Could not find Intent.setPackage in fvt->dc.")
        }
        reviewIntentFactory.replaceInstruction(packageRestrictionIndex, "nop")

        // thz.a() is used by the original flow as a Photos-installed check and for
        // version metadata. Point it at Pixel Camera itself so it remains non-null.
        mutableMethod("Lthz;", "a")
            .replaceConstString("com.google.android.apps.photos", "com.google.android.GoogleCamera")

        // The original flow checks these before it runs the transition callback.
        // Photos is no longer required, so treat the review service as enabled/not paused.
        mutableMethod("Lthz;", "c").addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        mutableMethod("Lthz;", "d").stubReturnValue()

        // Carry the selected primary URI in ClipData as well as Intent.data so Android
        // propagates the temporary read grant to compatible gallery activities.
        val launchReview = mutableMethod(
            "Lmbw;",
            "e",
            "Landroid/content/Intent;",
            "Landroid/view/View;",
            "Landroid/graphics/Bitmap;"
        )
        launchReview.ensureRegisters(2)
        launchReview.addInstructions(
            0,
            """
                invoke-virtual {p1}, Landroid/content/Intent;->getData()Landroid/net/Uri;
                move-result-object v0
                const/4 v1, 0x0
                invoke-static {v1, v0}, Landroid/content/ClipData;->newRawUri(Ljava/lang/CharSequence;Landroid/net/Uri;)Landroid/content/ClipData;
                move-result-object v1
                invoke-virtual {p1, v1}, Landroid/content/Intent;->setClipData(Landroid/content/ClipData;)V
                const/4 v0, 0x1
                invoke-virtual {p1, v0}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;
            """.trimIndent()
        )

        // resolveActivity() is subject to Android 11+ package visibility. Declare
        // queries by action, not by package, so all compatible gallery handlers are visible.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val queries = manifest.elements("queries").firstOrNull()
                ?: manifest.root.insertChild(0, "queries")

            listOf(
                "android.provider.action.REVIEW",
                "android.provider.action.REVIEW_SECURE"
            ).forEach { reviewAction ->
                val alreadyDeclared = queries.children("intent").any { intent ->
                    intent.elements("action").any {
                        it.attribute("android:name") == reviewAction
                    }
                }
                if (!alreadyDeclared) {
                    queries.appendChild("intent") {
                        appendChild("action") {
                            setAttribute("android:name", reviewAction)
                        }
                        appendChild("data") {
                            setAttribute("android:mimeType", "image/*")
                        }
                    }
                }
            }
        }
    }
}
