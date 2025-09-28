/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package biometric_testing_hikvision;

/**
 *
 * @author dilip
 */
import com.sun.jna.Native;
import com.sun.jna.Pointer;

public class HikvisionLoginTest {

    public interface HCNetSDK extends com.sun.jna.Library {
        HCNetSDK INSTANCE = Native.load("HCNetSDK", HCNetSDK.class);

        boolean NET_DVR_Init();
        boolean NET_DVR_Cleanup();
        int NET_DVR_GetLastError();

        class NET_DVR_USER_LOGIN_INFO extends com.sun.jna.Structure {
            public byte[] sDeviceAddress = new byte[129];
            public byte[] sUserName = new byte[64];
            public byte[] sPassword = new byte[64];
            public short wPort;
            public byte byUseTransport;
            public byte byRes1;
            public Pointer lpUser;
            public byte[] byRes2 = new byte[128];

            @Override
            protected java.util.List<String> getFieldOrder() {
                return java.util.Arrays.asList("sDeviceAddress","sUserName","sPassword","wPort",
                        "byUseTransport","byRes1","lpUser","byRes2");
            }
        }

        class NET_DVR_DEVICEINFO_V40 extends com.sun.jna.Structure {
            public byte[] byRes = new byte[256];
            @Override
            protected java.util.List<String> getFieldOrder() {
                return java.util.Arrays.asList("byRes");
            }
        }

        int NET_DVR_Login_V40(NET_DVR_USER_LOGIN_INFO loginInfo, NET_DVR_DEVICEINFO_V40 deviceInfo);
        boolean NET_DVR_Logout(int userID);
    }

    public static void main(String[] args) {
        HCNetSDK sdk = HCNetSDK.INSTANCE;

        if (!sdk.NET_DVR_Init()) {
            System.out.println("SDK init failed");
            return;
        }

        HCNetSDK.NET_DVR_USER_LOGIN_INFO loginInfo = new HCNetSDK.NET_DVR_USER_LOGIN_INFO();
        System.arraycopy("172.20.10.4".getBytes(), 0, loginInfo.sDeviceAddress, 0, "172.20.10.4".length());
        System.arraycopy("admin".getBytes(), 0, loginInfo.sUserName, 0, "admin".length());
        System.arraycopy("FV7721479".getBytes(), 0, loginInfo.sPassword, 0, "FV7721479".length());
        loginInfo.wPort = 8080;  // SDK port

        HCNetSDK.NET_DVR_DEVICEINFO_V40 deviceInfo = new HCNetSDK.NET_DVR_DEVICEINFO_V40();

        int userID = sdk.NET_DVR_Login_V40(loginInfo, deviceInfo);
        if (userID < 0) {
            System.out.println("Login failed, error code: " + sdk.NET_DVR_GetLastError());
        } else {
            System.out.println("Login successful! UserID: " + userID);
            sdk.NET_DVR_Logout(userID);
        }

        sdk.NET_DVR_Cleanup();
    }
}

