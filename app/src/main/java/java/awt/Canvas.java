/*
 * Minimal compatibility type for the legacy LWJGL Android interface.
 * Android has no java.awt implementation; this class is only used as
 * the parameter type in the bundled DisplayImplementation API.
 */
package java.awt;

public class Canvas {
    public Canvas() {
    }
}