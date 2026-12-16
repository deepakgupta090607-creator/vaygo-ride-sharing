package com.vaygo.dao;

import com.vaygo.database.DBConnection;
import com.vaygo.model.Complaint;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Complaint DAO for administrative dispute handling and campus safety.
 */
public class ComplaintDAO {

    public int fileComplaint(Complaint c) throws SQLException {
        String sql = "INSERT INTO complaints (filed_by, accused_user_id, ride_id, subject, description, status) VALUES (?, ?, ?, ?, ?, ?)";
        int genId = DBConnection.executeInsert(sql,
                c.getFiledBy(),
                c.getAccusedUserId(),
                c.getRideId(),
                c.getSubject(),
                c.getDescription(),
                c.getStatus() != null ? c.getStatus() : "OPEN"
        );
        if (genId > 0) c.setComplaintId(genId);
        return genId;
    }

    public List<Complaint> getAllComplaints() throws SQLException {
        String sql = "SELECT c.*, u1.name AS filer_name, u2.name AS accused_name "
                + "FROM complaints c "
                + "JOIN users u1 ON c.filed_by = u1.user_id "
                + "JOIN users u2 ON c.accused_user_id = u2.user_id "
                + "ORDER BY c.complaint_id DESC";
        return DBConnection.queryList(sql, this::mapResultSetToComplaint);
    }

    public boolean updateComplaintStatus(int complaintId, String status, String adminNotes) throws SQLException {
        return DBConnection.executeUpdate(
                "UPDATE complaints SET status = ?, admin_notes = ? WHERE complaint_id = ?",
                status, adminNotes, complaintId
        ) > 0;
    }

    private Complaint mapResultSetToComplaint(ResultSet rs) throws SQLException {
        Complaint c = new Complaint(
                rs.getInt("complaint_id"),
                rs.getInt("filed_by"),
                rs.getInt("accused_user_id"),
                (Integer) rs.getObject("ride_id"),
                rs.getString("subject"),
                rs.getString("description"),
                rs.getString("status"),
                rs.getString("admin_notes")
        );
        c.setCreatedAt(rs.getTimestamp("created_at"));
        c.setFilerName(rs.getString("filer_name"));
        c.setAccusedName(rs.getString("accused_name"));
        return c;
    }
}
