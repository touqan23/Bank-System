package Classes;

public class Authz {

    public static void requireRole(User user, Role... allowed) {
        if (user == null) {
            throw new SecurityException("No user context (null).");
        }

        for (Role r : allowed) {
            if (user.getRole() == r) return;
        }

        throw new SecurityException(
                "Access denied. Required role(s): " + rolesToString(allowed)
                        + " | Your role: " + user.getRole()
        );
    }

    private static String rolesToString(Role... roles) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < roles.length; i++) {
            sb.append(roles[i]);
            if (i < roles.length - 1) sb.append(", ");
        }
        return sb.toString();
    }
}
