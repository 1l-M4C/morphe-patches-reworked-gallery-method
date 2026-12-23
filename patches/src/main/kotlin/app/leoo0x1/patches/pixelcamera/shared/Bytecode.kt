package app.leoo0x1.patches.pixelcamera.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.lang.reflect.Field

/**
 * The method [name] of [classDescriptor] with the given smali [parameterTypes].
 *
 * @throws PatchException If the class or the method does not exist, which means the patch
 * does not support the version of the APK.
 */
internal fun mutableMethod(
    classDescriptor: String,
    name: String,
    vararg parameterTypes: String
): MutableMethod = mutableClassDefBy(classDescriptor).methods.firstOrNull { method ->
    method.name == name &&
        (parameterTypes.isEmpty() || method.parameterTypes.map { it.toString() } == parameterTypes.toList())
} ?: throw PatchException("Could not find $classDescriptor->$name(${parameterTypes.joinToString("")})")

/**
 * The body of the method.
 *
 * @throws PatchException If the method has no body, such as a native or abstract method.
 */
internal val MutableMethod.implementationOrThrow: MutableMethodImplementation
    get() = implementation ?: throw PatchException("The method $definingClass->$name has no body.")


/**
 * Adds local scratch registers while preserving parameter access through pN aliases.
 */
internal fun MutableMethod.ensureRegisters(needed: Int) {
    val implementation = implementationOrThrow
    if (needed <= 0) return
    val field = registerCountField ?: throw PatchException(
        "MutableMethodImplementation has no registerCount field; dexlib2 layout changed."
    )
    field.setInt(implementation, implementation.registerCount + needed)
}

private val registerCountField: Field? = run {
    MutableMethodImplementation::class.java.getDeclaredField("registerCount")
        .apply { isAccessible = true }
}

/**
 * Makes a void method return immediately without doing anything. The original body stays as
 * unreachable code, which keeps its labels, try blocks and register frame valid.
 */
internal fun MutableMethod.stubVoid() = addInstructions(0, "return-void")

/**
 * Makes a method with a primitive or object return type return 0 or null. The original body
 * stays as unreachable code, which keeps its labels, try blocks and register frame valid.
 */
internal fun MutableMethod.stubReturnValue() {
    val returnInstruction = if (returnType.startsWith("L") || returnType.startsWith("[")) {
        "return-object v0"
    } else {
        "return v0"
    }

    addInstructions(0, "const/4 v0, 0x0\n$returnInstruction")
}

/**
 * Replaces the first `const-string` instruction holding [oldValue] with one holding
 * [newValue], keeping the register the original instruction wrote to.
 */
internal fun MutableMethod.replaceConstString(oldValue: String, newValue: String) {
    val index = implementationOrThrow.instructions.indexOfFirst { instruction ->
        instruction is ReferenceInstruction &&
            (instruction.reference as? StringReference)?.string == oldValue
    }
    if (index < 0) {
        throw PatchException("The method $definingClass->$name has no string \"$oldValue\".")
    }

    val register = getInstruction<OneRegisterInstruction>(index).registerA
    replaceInstruction(index, "const-string v$register, \"$newValue\"")
}
