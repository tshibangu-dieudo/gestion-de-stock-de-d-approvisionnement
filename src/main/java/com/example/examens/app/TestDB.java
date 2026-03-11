package com.example.examens.app;

import com.example.examens.util.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;

public class TestDB {
    public static void main(String[] args) {
        try (Connection conn = DBUtil.getConnection()) {
            if (conn != null) {
                System.out.println("Connexion à MySQL réussie !");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}