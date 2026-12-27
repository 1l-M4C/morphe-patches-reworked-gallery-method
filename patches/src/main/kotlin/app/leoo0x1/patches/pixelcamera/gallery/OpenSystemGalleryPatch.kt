package app.leoo0x1.patches.pixelcamera.gallery

import app.leoo0x1.patches.pixelcamera.shared.Constants.COMPATIBILITY_PIXEL_CAMERA
import app.leoo0x1.patches.pixelcamera.shared.mutableMethod
import app.leoo0x1.patches.pixelcamera.shared.implementationOrThrow
import app.leoo0x1.patches.pixelcamera.shared.stubReturnValue
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val openSystemGalleryPatch = patch(
    name = "Open gallery instead of Google Photos",
    description = "Routes Pixel Camera's thumbnail review intent to 3rd party gallery app, " +
        "preserving the selected-photo URI and temporary read permission."
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA)

    execute {
        // fvt.dc(boolean, boolean, boolean, long[]): force Android's standard review
        // actions instead of the proprietary Google Photos Mars review actions.
        val reviewIntentFactory = mutableMethod("Lfvt;", "dc", "Z", "Z", "Z", "[J")
        reviewIntentFactory.addInstructions(0, "const/4 p1, 0x0")

        // Remove Intent.setPackage("com.google.android.apps.photos").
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

     mutableMethod("Lthz;", "a").addInstructions(
    0,
    """
        iget-object v0, p0, Lthz;->b:Landroid/content/Context;
        invoke-virtual {v0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;
        move-result-object v1
        invoke-virtual {v0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;
        move-result-object v0
        const/4 v2, 0x0
        invoke-virtual {v0, v1, v2}, Landroid/content/pm/PackageManager;->getPackageInfo(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;
        move-result-object v0
        return-object v0
    """.trimIndent()
)

        // Photos is no longer required, so treat the review service as enabled/not paused.
        mutableMethod("Lthz;", "c").addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        mutableMethod("Lthz;", "d").stubReturnValue()
        mutableMethod("Lthz;", "b").stubReturnValue()
val trustCheck = mutableMethod("Lkte;", "a", "Ljava/lang/String;")
trustCheck.addInstructionsWithLabels(
    0,
    """
        const-string v0, "com.nobloat.gallery"
        invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :original
        return v0
    """.trimIndent(),
    ExternalLabel("original", trustCheck.getInstruction(0))
)

        // Carry the selected URI and explicitly route the review intent to the user's gallery.
        val launchReview = mutableMethod(
            "Lmbw;",
            "e",
            "Landroid/content/Intent;",
            "Landroid/view/View;",
            "Landroid/graphics/Bitmap;"
        )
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

        // Declare the review actions for Android 11+ package visibility.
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
