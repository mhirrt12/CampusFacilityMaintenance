
package com.dbu.campusmaintenance.data.model

import java.security.SecureRandom

object UsernameGenerator {

    private val random = SecureRandom()

    fun generateCandidate(): String {
        val number = random.nextInt(100_000_000)
        return "DBU" + number.toString().padStart(8, '0')
    }

    fun isValid(username: String): Boolean {
        return username.matches(Regex("^DBU\\d{8}$"))
    }
}
