package com.mgh.pmdm.android

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.*
import java.sql.Connection
import java.sql.PreparedStatement

class LoginActivity : AppCompatActivity() {

    private lateinit var erabiltzaileaField: EditText
    private lateinit var pasahitzaField: EditText
    private lateinit var loginBtn: Button

    private var saiakerak = 0
    private val maxSaiakerak = 3

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        erabiltzaileaField = findViewById(R.id.erabiltzailea)
        pasahitzaField = findViewById(R.id.pasahitza)
        loginBtn = findViewById(R.id.loginBtn)

        loginBtn.setOnClickListener {
            val user = erabiltzaileaField.text.toString().trim()
            val pass = pasahitzaField.text.toString().trim()
            loginEgin(user, pass)
        }
    }

    private fun loginEgin(user: String, pass: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val emaitza = erabiltzaileaKonprobatu(user, pass)

            withContext(Dispatchers.Main) {
                if (emaitza) {
                    Toast.makeText(
                        this@LoginActivity,
                        "Ongi etorri $user!",
                        Toast.LENGTH_SHORT
                    ).show()

                    // TODO: Pantaila berria ireki

                } else {
                    saiakerak++

                    if (saiakerak >= maxSaiakerak) {
                        Toast.makeText(
                            this@LoginActivity,
                            "3 saiakera huts egin dituzu. Aplikazioa itxiko da.",
                            Toast.LENGTH_LONG
                        ).show()
                        finishAffinity()
                    } else {
                        Toast.makeText(
                            this@LoginActivity,
                            "Erabiltzailea edo pasahitza okerra. Saiatu berriro.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    private fun erabiltzaileaKonprobatu(user: String, pass: String): Boolean {
        return try {
            val konexioa: Connection? = DB_Konexioa.konexioaLortu()

            if (konexioa != null) {

                val sql = """
                    SELECT 1 
                    FROM langileak 
                    WHERE erabiltzailea = ? 
                    AND pasahitza = ?
                """.trimIndent()

                val pst: PreparedStatement = konexioa.prepareStatement(sql)
                pst.setString(1, user)
                pst.setString(2, pass)

                val rs = pst.executeQuery()
                val aurkitua = rs.next()

                rs.close()
                pst.close()
                konexioa.close()

                aurkitua
            } else {
                false
            }

        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
