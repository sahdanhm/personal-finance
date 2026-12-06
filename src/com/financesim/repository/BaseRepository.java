package com.financesim.repository;

import com.financesim.exception.PenyimpananException;

import java.sql.Connection;
import java.sql.SQLException;

public abstract class BaseRepository {
    protected final Database database;

    protected BaseRepository(Database database) {
        this.database = database;
    }

    protected Connection getConnection() throws PenyimpananException {
        return database.getConnection();
    }

    @FunctionalInterface
    protected interface AksiTransaksi {
        void jalankan(Connection conn) throws SQLException;
    }

    protected void jalankanDalamTransaksi(AksiTransaksi aksi) throws PenyimpananException {
        Connection conn = getConnection();
        try {
            conn.setAutoCommit(false);
            aksi.jalankan(conn);
            conn.commit();
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
            throw new PenyimpananException("Transaksi basis data gagal: " + e.getMessage(), e);
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }
}
