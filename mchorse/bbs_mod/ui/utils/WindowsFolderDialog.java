package mchorse.bbs_mod.ui.utils;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.WString;
import com.sun.jna.platform.win32.Ole32;
import com.sun.jna.platform.win32.COM.COMUtils;
import com.sun.jna.platform.win32.COM.Unknown;
import com.sun.jna.platform.win32.Guid.GUID;
import com.sun.jna.platform.win32.WinNT.HRESULT;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;
import com.sun.jna.win32.StdCallLibrary;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class WindowsFolderDialog {
   private static final GUID CLSID_FILE_OPEN_DIALOG = new GUID("{DC1C5A9C-E88A-4DDE-A5A1-60F82A20AEF7}");
   private static final GUID IID_FILE_OPEN_DIALOG = new GUID("{D57C7288-D4AD-4768-BE02-9D969532D960}");
   private static final GUID IID_SHELL_ITEM = new GUID("{43826D1E-E718-42EE-BC55-A1E261C37BFE}");
   private static final int CLSCTX_INPROC_SERVER = 1;
   private static final int FOS_PICKFOLDERS = 32;
   private static final int FOS_FORCEFILESYSTEM = 64;
   private static final int SIGDN_FILESYSPATH = -2147123200;

   public static String pick(String title, String folder) {
      HRESULT initialized = Ole32.INSTANCE.CoInitializeEx(null, 2);
      boolean owned = COMUtils.SUCCEEDED(initialized);

      String var7;
      try {
         PointerByReference created = new PointerByReference();
         HRESULT hr = Ole32.INSTANCE.CoCreateInstance(CLSID_FILE_OPEN_DIALOG, null, 1, IID_FILE_OPEN_DIALOG, created);
         if (COMUtils.FAILED(hr)) {
            throw new RuntimeException("Couldn't create the file open dialog: " + hr.intValue());
         }

         WindowsFolderDialog.FileDialog dialog = new WindowsFolderDialog.FileDialog(created.getValue());

         try {
            var7 = pick(dialog, title, folder);
         } finally {
            dialog.Release();
         }
      } finally {
         if (owned) {
            Ole32.INSTANCE.CoUninitialize();
         }
      }

      return var7;
   }

   private static String pick(WindowsFolderDialog.FileDialog dialog, String title, String folder) {
      IntByReference options = new IntByReference();
      dialog.getOptions(options);
      dialog.setOptions(options.getValue() | 32 | 64);
      if (title != null) {
         dialog.setTitle(new WString(title));
      }

      setFolder(dialog, folder);
      if (COMUtils.FAILED(dialog.show(null))) {
         return null;
      } else {
         PointerByReference picked = new PointerByReference();
         if (COMUtils.FAILED(dialog.getResult(picked))) {
            return null;
         } else {
            WindowsFolderDialog.ShellItem item = new WindowsFolderDialog.ShellItem(picked.getValue());

            Object pointer;
            try {
               PointerByReference name = new PointerByReference();
               if (!COMUtils.FAILED(item.getDisplayName(-2147123200, name))) {
                  Pointer pointerx = name.getValue();

                  try {
                     return pointerx.getWideString(0L);
                  } finally {
                     Ole32.INSTANCE.CoTaskMemFree(pointerx);
                  }
               }

               pointer = null;
            } finally {
               item.Release();
            }

            return (String)pointer;
         }
      }
   }

   private static void setFolder(WindowsFolderDialog.FileDialog dialog, String folder) {
      if (folder != null && !folder.isEmpty()) {
         try {
            PointerByReference item = new PointerByReference();
            HRESULT hr = WindowsFolderDialog.Shell.INSTANCE.SHCreateItemFromParsingName(new WString(folder), null, IID_SHELL_ITEM, item);
            if (COMUtils.SUCCEEDED(hr)) {
               WindowsFolderDialog.ShellItem shellItem = new WindowsFolderDialog.ShellItem(item.getValue());
               dialog.setFolder(shellItem.getPointer());
               shellItem.Release();
            }
         } catch (Throwable var5) {
            var5.printStackTrace();
         }
      }
   }

   private static HRESULT hresult(int value) {
      return new HRESULT(value);
   }

   @Environment(EnvType.CLIENT)
   private static class FileDialog extends Unknown {
      public FileDialog(Pointer pointer) {
         super(pointer);
      }

      public HRESULT show(Pointer owner) {
         return WindowsFolderDialog.hresult(this._invokeNativeInt(3, new Object[]{this.getPointer(), owner}));
      }

      public HRESULT setOptions(int options) {
         return WindowsFolderDialog.hresult(this._invokeNativeInt(9, new Object[]{this.getPointer(), options}));
      }

      public HRESULT getOptions(IntByReference options) {
         return WindowsFolderDialog.hresult(this._invokeNativeInt(10, new Object[]{this.getPointer(), options}));
      }

      public HRESULT setFolder(Pointer item) {
         return WindowsFolderDialog.hresult(this._invokeNativeInt(12, new Object[]{this.getPointer(), item}));
      }

      public HRESULT setTitle(WString title) {
         return WindowsFolderDialog.hresult(this._invokeNativeInt(17, new Object[]{this.getPointer(), title}));
      }

      public HRESULT getResult(PointerByReference item) {
         return WindowsFolderDialog.hresult(this._invokeNativeInt(20, new Object[]{this.getPointer(), item}));
      }
   }

   @Environment(EnvType.CLIENT)
   private interface Shell extends StdCallLibrary {
      WindowsFolderDialog.Shell INSTANCE = (WindowsFolderDialog.Shell)Native.load("shell32", WindowsFolderDialog.Shell.class);

      HRESULT SHCreateItemFromParsingName(WString var1, Pointer var2, GUID var3, PointerByReference var4);
   }

   @Environment(EnvType.CLIENT)
   private static class ShellItem extends Unknown {
      public ShellItem(Pointer pointer) {
         super(pointer);
      }

      public HRESULT getDisplayName(int form, PointerByReference name) {
         return WindowsFolderDialog.hresult(this._invokeNativeInt(5, new Object[]{this.getPointer(), form, name}));
      }
   }
}
