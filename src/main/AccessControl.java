package main;

import javax.swing.JButton;
import database.account;
import java.util.Map;
import java.util.HashMap;
import java.util.Arrays;

/**
 * Centralized access control helper for UI components.
 * Use AccessControl.setButtonPermission(button, acc, "action_key") to
 * enable/disable and set an explanatory tooltip when disabled.
 */
public class AccessControl {

    public static final int INTERN = 1;
    public static final int HANDLER = 2;
    public static final int CLERK = 3;
    public static final int AUDITOR = 4;
    public static final int MANAGER = 5;
    public static final int ADMIN = 6;

    private static Map<String,int[]> allowed = new HashMap<>();

    static {
        // define allowed roles for each action
        allowed.put("add_asset", new int[]{HANDLER, MANAGER, ADMIN});
        allowed.put("edit_asset", new int[]{MANAGER, ADMIN});
        allowed.put("transfer", new int[]{CLERK, MANAGER, ADMIN});
        allowed.put("distribute", new int[]{AUDITOR, MANAGER, ADMIN});
        allowed.put("dispose", new int[]{HANDLER, MANAGER, ADMIN});
        allowed.put("liquidate", new int[]{CLERK, MANAGER, ADMIN});
        allowed.put("manage_building", new int[]{MANAGER, ADMIN});
        allowed.put("process_payment", new int[]{AUDITOR, MANAGER, ADMIN});
        allowed.put("cancel_liquidation", new int[]{CLERK, MANAGER, ADMIN});
        allowed.put("export", new int[]{INTERN, AUDITOR, MANAGER, ADMIN});
        allowed.put("manage_receivers", new int[]{AUDITOR, MANAGER, ADMIN});
        allowed.put("add_receiver", new int[]{AUDITOR, MANAGER, ADMIN});
        allowed.put("edit_receiver", new int[]{AUDITOR, MANAGER, ADMIN});
        allowed.put("delete_receiver", new int[]{MANAGER, ADMIN});
        allowed.put("see_accounts", new int[]{ADMIN});
    }

    public static String roleName(int lvl) {
        switch (lvl) {
            case INTERN: return "Inventory Intern";
            case HANDLER: return "Asset Handler";
            case CLERK: return "Inventory Clerk";
            case AUDITOR: return "Inventory Auditor";
            case MANAGER: return "Inventory Manager";
            case ADMIN: return "Administrator";
            default: return "Unknown";
        }
    }

    public static boolean isAllowed(account acc, String action) {
        if (acc == null) return false;
        int lvl = acc.access_lvl;
        int[] arr = allowed.get(action);
        if (arr == null) return false; // by default deny
        for (int a : arr) if (a == lvl) return true;
        return false;
    }

    public static void setButtonPermission(JButton btn, account acc, String action) {
        boolean allowedFlag = isAllowed(acc, action);
        btn.setEnabled(allowedFlag);
        if (!allowedFlag) {
            int[] arr = allowed.get(action);
            if (arr == null || arr.length == 0) {
                btn.setToolTipText("Action restricted");
            } else {
                StringBuilder sb = new StringBuilder();
                sb.append("Requires: ");
                for (int i = 0; i < arr.length; i++) {
                    if (i > 0) sb.append(", ");
                    sb.append(roleName(arr[i]));
                }
                btn.setToolTipText(sb.toString());
            }
        } else {
            btn.setToolTipText(null);
        }
    }
}
