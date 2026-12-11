package com.titanai.offline;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

/** Opt-in, allowlisted navigation helper. It deliberately does not read or store screen text. */
public final class TitanAccessibilityService extends AccessibilityService {
    private static volatile TitanAccessibilityService instance;

    @Override public void onServiceConnected() { super.onServiceConnected(); instance=this; }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) { /* No screen content collection. */ }
    @Override public void onInterrupt() { }
    @Override public void onDestroy() { if(instance==this) instance=null; super.onDestroy(); }

    public static boolean isConnected() { return instance!=null; }

    public static boolean performAction(int action) {
        TitanAccessibilityService service=instance;
        if(service==null) return false;
        switch(action) {
            case 0: return service.performGlobalAction(GLOBAL_ACTION_BACK);
            case 1: return service.performGlobalAction(GLOBAL_ACTION_HOME);
            case 2: return service.performGlobalAction(GLOBAL_ACTION_RECENTS);
            case 3: return service.performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS);
            case 4: return service.performGlobalAction(GLOBAL_ACTION_QUICK_SETTINGS);
            case 5: return service.scrollActiveWindow(true);
            case 6: return service.scrollActiveWindow(false);
            default: return false;
        }
    }

    private boolean scrollActiveWindow(boolean forward) {
        AccessibilityNodeInfo root=getRootInActiveWindow();
        if(root==null) return false;
        try { return findScrollableAndScroll(root,forward); }
        finally { root.recycle(); }
    }

    private boolean findScrollableAndScroll(AccessibilityNodeInfo node, boolean forward) {
        if(node==null) return false;
        if(node.isScrollable()) {
            int action=forward?AccessibilityNodeInfo.ACTION_SCROLL_FORWARD:AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD;
            if(node.performAction(action)) return true;
        }
        for(int i=0;i<node.getChildCount();i++) {
            AccessibilityNodeInfo child=node.getChild(i);
            if(child!=null) {
                boolean done=findScrollableAndScroll(child,forward);
                child.recycle();
                if(done) return true;
            }
        }
        return false;
    }
}
