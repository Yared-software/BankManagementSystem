package bankmanagement.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** Writes audit records. Never pass passwords, codes or tokens. */
public class AuditLogDAO {

    public void log(Connection con, Long actorUserId, String action,
                    String entityType, Long entityId) throws SQLException {

        String sql = "INSERT INTO audit_logs "
                + "(actor_user_id, action, entity_type, entity_id) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setLong(1, actorUserId);
            stmt.setString(2, action);
            stmt.setString(3, entityType);
            stmt.setString(4, String.valueOf(entityId));
            stmt.executeUpdate();
        }
    }
}
