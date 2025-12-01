package com.mgh.pmdm.android

import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException

    object DB_Konexioa {

        private const val URL = "jdbc:mysql://localhost:3306/jatetxea"
        private const val USER = "root"
        private const val PASSWORD = "abc123ABC"

        fun konexioaLortu(): Connection? {
            return try {
                Class.forName("com.mysql.cj.jdbc.Driver")
                DriverManager.getConnection(URL, USER, PASSWORD)
            } catch (e: ClassNotFoundException) {
                e.printStackTrace()
                null
            } catch (e: SQLException) {
                e.printStackTrace()
                null
            }
        }
    }

