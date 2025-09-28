/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package biometric_testing_hikvision;

/**
 *
 * @author dilip
 */
import com.sun.jna.*;
import com.sun.jna.ptr.IntByReference;

public interface HCNetSDK extends Library {
    HCNetSDK INSTANCE = Native.load("HCNetSDK", HCNetSDK.class);

    // Basic
    boolean NET_DVR_Init();
    boolean NET_DVR_Cleanup();

    int NET_DVR_GetLastError();

    // Login
    public static class NET_DVR_USER_LOGIN_INFO extends Structure {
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
            return java.util.Arrays.asList("sDeviceAddress", "sUserName", "sPassword",
                    "wPort", "byUseTransport", "byRes1", "lpUser", "byRes2");
        }
    }

    public static class NET_DVR_DEVICEINFO_V40 extends Structure {
        public HCNetSDK.NET_DVR_DEVICEINFO_V30 struDeviceV30;
        public byte bySupportLock;
        public byte byRetryLoginTime;
        public byte byPasswordLevel;
        public byte byRes1;
        public int dwSurplusLockTime;
        public byte byRes2;
        public byte byRes3;
        public byte[] byRes = new byte[244];

        @Override
        protected java.util.List<String> getFieldOrder() {
            return java.util.Arrays.asList("struDeviceV30", "bySupportLock", "byRetryLoginTime",
                    "byPasswordLevel", "byRes1", "dwSurplusLockTime", "byRes2", "byRes3", "byRes");
        }
    }

    public static class NET_DVR_DEVICEINFO_V30 extends Structure {
        public byte[] sSerialNumber = new byte[48];
        public byte byAlarmInPortNum;
        public byte byAlarmOutPortNum;
        public byte byDiskNum;
        public byte byDVRType;
        public byte byChanNum;
        public byte byStartChan;
        public byte byAudioChanNum;
        public byte byIPChanNum;
        public byte[] byRes1 = new byte[24];
        public int wDevType;
        public byte[] byRes2 = new byte[16];

        @Override
        protected java.util.List<String> getFieldOrder() {
            return java.util.Arrays.asList("sSerialNumber", "byAlarmInPortNum", "byAlarmOutPortNum",
                    "byDiskNum", "byDVRType", "byChanNum", "byStartChan", "byAudioChanNum",
                    "byIPChanNum", "byRes1", "wDevType", "byRes2");
        }
    }

    int NET_DVR_Login_V40(NET_DVR_USER_LOGIN_INFO pLoginInfo, NET_DVR_DEVICEINFO_V40 pDeviceInfo);

    boolean NET_DVR_Logout(int iUserID);

    // Remote Config
    int NET_DVR_StartRemoteConfig(int lUserID, int dwCommand, Pointer lpInBuffer, int dwInBufferLen,
                                  FRemoteConfigCallback cbStateCallback, Pointer pUserData);

    boolean NET_DVR_StopRemoteConfig(int lHandle);

    interface FRemoteConfigCallback extends Callback {
        void invoke(int dwType, Pointer lpBuffer, int dwBufLen, Pointer pUserData);
    }

    // Constants
    int NET_DVR_GET_ACS_EVENT = 2550; // Command for ACS Events
}
