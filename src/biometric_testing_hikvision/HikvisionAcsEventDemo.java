/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package biometric_testing_hikvision;

/**
 *
 * @author dilip
 */
import com.sun.jna.Pointer;

public class HikvisionAcsEventDemo {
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
        loginInfo.wPort = 8080;

        HCNetSDK.NET_DVR_DEVICEINFO_V40 devInfo = new HCNetSDK.NET_DVR_DEVICEINFO_V40();

        int userId = sdk.NET_DVR_Login_V40(loginInfo, devInfo);
        if (userId < 0) {
            System.out.println("Login failed, error: " + sdk.NET_DVR_GetLastError());
            return;
        }

        System.out.println("Login successful, userID=" + userId);

        HCNetSDK.FRemoteConfigCallback callback = new HCNetSDK.FRemoteConfigCallback() {
            public void invoke(int dwType, Pointer lpBuffer, int dwBufLen, Pointer pUserData) {
                if (dwType == 0) { // data callback
                    byte[] data = lpBuffer.getByteArray(0, dwBufLen);
                    String xml = new String(data);
                    System.out.println("ACS Event Received:\n" + xml);
                } else {
                    System.out.println("Callback type: " + dwType);
                }
            }
        };

        int handle = sdk.NET_DVR_StartRemoteConfig(
                userId,
                HCNetSDK.NET_DVR_GET_ACS_EVENT,
                null,
                0,
                callback,
                null
        );

        if (handle < 0) {
            System.out.println("StartRemoteConfig failed, error: " + sdk.NET_DVR_GetLastError());
            sdk.NET_DVR_Logout(userId);
            sdk.NET_DVR_Cleanup();
            return;
        }

        System.out.println("Listening for ACS events... Press Ctrl+C to stop.");

        // Keep running
        try {
            Thread.sleep(Long.MAX_VALUE);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        sdk.NET_DVR_StopRemoteConfig(handle);
        sdk.NET_DVR_Logout(userId);
        sdk.NET_DVR_Cleanup();
    }
}

