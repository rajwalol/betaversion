package krispy.util;

import krispy.client.KrispyClient;
import krispy.util.SecureString;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.glfw.GLFW;

public final class Unknown2 {
    public static CharSequence getKey(int n) {
        switch (n) {
            case -1: {
                return SecureString.of("Unknown");
            }
            case 0: {
                return SecureString.of("LMB");
            }
            case 1: {
                return SecureString.of("RMB");
            }
            case 2: {
                return SecureString.of("MMB");
            }
            case 3: {
                return SecureString.of("Mouse 4");
            }
            case 4: {
                return SecureString.of("Mouse 5");
            }
            case 5: {
                return SecureString.of("Mouse 6");
            }
            case 6: {
                return SecureString.of("Mouse 7");
            }
            case 7: {
                return SecureString.of("Mouse 8");
            }
            case 32: {
                return SecureString.of("Space");
            }
            case 39: {
                return SecureString.of("Apostrophe");
            }
            case 44: {
                return SecureString.of("Comma");
            }
            case 59: {
                return SecureString.of("Semicolon");
            }
            case 61: {
                return SecureString.of("Equals");
            }
            case 91: {
                return SecureString.of("Left Bracket");
            }
            case 92: {
                return SecureString.of("Backslash");
            }
            case 93: {
                return SecureString.of("Right Bracket");
            }
            case 96: {
                return SecureString.of("Grave Accent");
            }
            case 161: {
                return SecureString.of("World 1");
            }
            case 162: {
                return SecureString.of("World 2");
            }
            case 256: {
                return SecureString.of("Esc");
            }
            case 257: {
                return SecureString.of("Enter");
            }
            case 258: {
                return SecureString.of("Tab");
            }
            case 259: {
                return SecureString.of("Backspace");
            }
            case 260: {
                return SecureString.of("Insert");
            }
            case 261: {
                return SecureString.of("Delete");
            }
            case 262: {
                return SecureString.of("Arrow Right");
            }
            case 263: {
                return SecureString.of("Arrow Left");
            }
            case 264: {
                return SecureString.of("Arrow Down");
            }
            case 265: {
                return SecureString.of("Arrow Up");
            }
            case 266: {
                return SecureString.of("Page Up");
            }
            case 267: {
                return SecureString.of("Page Down");
            }
            case 268: {
                return SecureString.of("Home");
            }
            case 269: {
                return SecureString.of("End");
            }
            case 280: {
                return SecureString.of("Caps Lock");
            }
            case 281: {
                return SecureString.of("Scroll Lock");
            }
            case 282: {
                return SecureString.of("Num Lock");
            }
            case 283: {
                return SecureString.of("Print Screen");
            }
            case 284: {
                return SecureString.of("Pause");
            }
            case 290: {
                return SecureString.of("F1");
            }
            case 291: {
                return SecureString.of("F2");
            }
            case 292: {
                return SecureString.of("F3");
            }
            case 293: {
                return SecureString.of("F4");
            }
            case 294: {
                return SecureString.of("F5");
            }
            case 295: {
                return SecureString.of("F6");
            }
            case 296: {
                return SecureString.of("F7");
            }
            case 297: {
                return SecureString.of("F8");
            }
            case 298: {
                return SecureString.of("F9");
            }
            case 299: {
                return SecureString.of("F10");
            }
            case 300: {
                return SecureString.of("F11");
            }
            case 301: {
                return SecureString.of("F12");
            }
            case 302: {
                return SecureString.of("F13");
            }
            case 303: {
                return SecureString.of("F14");
            }
            case 304: {
                return SecureString.of("F15");
            }
            case 305: {
                return SecureString.of("F16");
            }
            case 306: {
                return SecureString.of("F17");
            }
            case 307: {
                return SecureString.of("F18");
            }
            case 308: {
                return SecureString.of("F19");
            }
            case 309: {
                return SecureString.of("F20");
            }
            case 310: {
                return SecureString.of("F21");
            }
            case 311: {
                return SecureString.of("F22");
            }
            case 312: {
                return SecureString.of("F23");
            }
            case 313: {
                return SecureString.of("F24");
            }
            case 314: {
                return SecureString.of("F25");
            }
            case 335: {
                return SecureString.of("Numpad Enter");
            }
            case 340: {
                return SecureString.of("Left Shift");
            }
            case 341: {
                return SecureString.of("Left Control");
            }
            case 342: {
                return SecureString.of("Left Alt");
            }
            case 343: {
                return SecureString.of("Left Super");
            }
            case 344: {
                return SecureString.of("Right Shift");
            }
            case 345: {
                return SecureString.of("Right Control");
            }
            case 346: {
                return SecureString.of("Right Alt");
            }
            case 347: {
                return SecureString.of("Right Super");
            }
            case 348: {
                return SecureString.of("Menu");
            }
        }
        String string = GLFW.glfwGetKeyName((int)n, 0);
        return string == null ? SecureString.of("None") : StringUtils.capitalize((String)string);
    }

    public static boolean isKeyPressed(int n) {
        if (n < 0) {
            return false;
        }
        if (n <= 7) {
            if (GLFW.glfwGetMouseButton((long)KrispyClient.mc.method_22683().method_4490(), (int)n) != 1) return false;
            return true;
        }
        if (GLFW.glfwGetKey((long)KrispyClient.mc.method_22683().method_4490(), (int)n) != 1) return false;
        return true;
    }
}
