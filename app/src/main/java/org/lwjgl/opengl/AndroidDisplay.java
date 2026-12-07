/*
 * Copyright (c) 2002-2010 LWJGL Project
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are
 * met:
 *
 * * Redistributions of source code must retain the above copyright
 *   notice, this list of conditions and the following disclaimer.
 *
 * * Redistributions in binary form must reproduce the above copyright
 *   notice, this list of conditions and the following disclaimer in the
 *   documentation and/or other materials provided with the distribution.
 *
 * * Neither the name of 'LWJGL' nor the names of
 *   its contributors may be used to endorse or promote products derived
 *   from this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED
 * TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR
 * PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR
 * CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL,
 * EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO,
 * PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR
 * PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF
 * LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING
 * NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package org.lwjgl.opengl;

import java.awt.Canvas;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import org.lwjgl.LWJGLException;
import org.lwjgl.input.*;

/**
 * Android display backend. The Canvas type must match the bundled
 * lwjgl-android.jar DisplayImplementation method descriptor.
 */
public final class AndroidDisplay implements DisplayImplementation {

    private boolean mouseInside = true;
    private int window_x;
    private int window_y;
    public static int windowWidth = 1280;
    public static int windowHeight = 800;
    public static int mouseX;
    public static int mouseY;
    public static int mouseLastX;
    public static int mouseLastY;
    public static boolean mouseLeft;
    public static boolean grab;

    private static final ByteBuffer event_buffer = ByteBuffer.allocate(Mouse.EVENT_SIZE);
    private static EventQueue event_queue = new EventQueue(event_buffer.capacity());
    private static final EventQueue keyboardEventQueue = new EventQueue(Keyboard.EVENT_SIZE);
    private static final ByteBuffer keyboardEvent = ByteBuffer.allocate(Keyboard.EVENT_SIZE);
    private static final byte[] key_down_buffer = new byte[Keyboard.KEYBOARD_SIZE];

    public void createWindow(DisplayMode mode, Canvas parent, int x, int y) throws LWJGLException {
    }

    public void createWindow(DrawableLWJGL drawable, DisplayMode mode, Canvas parent, int x, int y) throws LWJGLException {
        createWindow(mode, parent, x, y);
    }

    public void destroyWindow() {}
    public void switchDisplayMode(DisplayMode mode) throws LWJGLException {}
    public void resetDisplayMode() {}
    public int getGammaRampLength() { return 0; }
    public void setGammaRamp(FloatBuffer gammaRamp) throws LWJGLException {
        throw new LWJGLException("Gamma ramp is not supported");
    }
    public String getAdapter() { return null; }
    public String getVersion() { return null; }
    public DisplayMode init() throws LWJGLException { return new DisplayMode(windowWidth, windowHeight); }
    public void setTitle(String title) {}
    public boolean isCloseRequested() { return false; }
    public boolean isVisible() { return true; }
    public boolean isActive() { return true; }
    public boolean isDirty() { return false; }
    public PeerInfo createPeerInfo(PixelFormat pixel_format) throws LWJGLException { return null; }
    public PeerInfo createPeerInfo(PixelFormat pixel_format, ContextAttribs attribs) throws LWJGLException {
        return createPeerInfo(pixel_format);
    }
    public void update() {}
    public void reshape(int x, int y, int width, int height) {}
    public DisplayMode[] getAvailableDisplayModes() throws LWJGLException {
        return new DisplayMode[] { new DisplayMode(windowWidth, windowHeight) };
    }

    public boolean hasWheel() { return true; }
    public int getButtonCount() { return 3; }
    public void createMouse() throws LWJGLException {}
    public void destroyMouse() {}
    public void pollMouse(IntBuffer coords, ByteBuffer buttons) {
        coords.put(0, grab ? mouseX - mouseLastX : mouseX);
        coords.put(1, grab ? mouseY - mouseLastY : mouseY);
        buttons.put(0, mouseLeft ? (byte) 1 : (byte) 0);
        mouseLastX = mouseX;
        mouseLastY = mouseY;
    }
    public void readMouse(ByteBuffer buffer) { event_queue.copyEvents(buffer); }
    public void setCursorPosition(int x, int y) {}
    public void grabMouse(boolean value) { grab = value; }
    public int getNativeCursorCapabilities() { return 0; }
    public void setNativeCursor(Object handle) throws LWJGLException {}
    public int getMinCursorSize() { return 0; }
    public int getMaxCursorSize() { return 0; }

    public void createKeyboard() throws LWJGLException {}
    public void destroyKeyboard() {}
    public void pollKeyboard(ByteBuffer keyDownBuffer) {
        int position = keyDownBuffer.position();
        keyDownBuffer.put(key_down_buffer);
        keyDownBuffer.position(position);
    }
    public void readKeyboard(ByteBuffer buffer) { keyboardEventQueue.copyEvents(buffer); }

    public static void setKey(int keycode, char keyChar, boolean down) {
        byte state = down ? (byte) 1 : (byte) 0;
        putKeyboardEvent(keycode, state, keyChar, System.nanoTime(), false);
        if (keycode >= 0 && keycode < key_down_buffer.length) key_down_buffer[keycode] = state;
    }
    private static void putKeyboardEvent(int keycode, byte state, int ch, long nanos, boolean repeat) {
        keyboardEvent.clear();
        keyboardEvent.putInt(keycode).put(state).putInt(ch).putLong(nanos).put(repeat ? (byte) 1 : (byte) 0);
        keyboardEvent.flip();
        keyboardEventQueue.putEvent(keyboardEvent);
    }

    public Object createCursor(int width, int height, int xHotspot, int yHotspot, int numImages,
                               IntBuffer images, IntBuffer delays) throws LWJGLException { return null; }
    public void destroyCursor(Object cursorHandle) {}
    public int getPbufferCapabilities() { return 0; }
    public boolean isBufferLost(PeerInfo handle) { return false; }
    public PeerInfo createPbuffer(int width, int height, PixelFormat format, ContextAttribs attribs,
                                  IntBuffer pixelFormatCaps, IntBuffer pBufferAttribs) throws LWJGLException {
        throw new LWJGLException("Pbuffers are not supported on Android");
    }
    public PeerInfo createPbuffer(int width, int height, PixelFormat format,
                                  IntBuffer pixelFormatCaps, IntBuffer pBufferAttribs) throws LWJGLException {
        throw new LWJGLException("Pbuffers are not supported on Android");
    }
    public void setPbufferAttrib(PeerInfo handle, int attrib, int value) { throw new UnsupportedOperationException(); }
    public void bindTexImageToPbuffer(PeerInfo handle, int buffer) { throw new UnsupportedOperationException(); }
    public void releaseTexImageFromPbuffer(PeerInfo handle, int buffer) { throw new UnsupportedOperationException(); }
    public int setIcon(ByteBuffer[] icons) { return 0; }
    public int getX() { return window_x; }
    public int getY() { return window_y; }
    public int getWidth() { return windowWidth; }
    public int getHeight() { return windowHeight; }
    public boolean isInsideWindow() { return mouseInside; }
    public void setResizable(boolean resizable) {}
    public boolean wasResized() { return false; }

    public static void putMouseEventWithCoords(byte button, byte state, int x, int y, int dz, long nanos) {
        event_buffer.clear();
        event_buffer.put(button).put(state).putInt(x).putInt(y).putInt(dz).putLong(nanos);
        event_buffer.flip();
        event_queue.putEvent(event_buffer);
    }
    public static void setMouseButtonInGrabMode(byte button, byte state) {
        putMouseEventWithCoords(button, state, 0, 0, 0, System.nanoTime());
    }
}