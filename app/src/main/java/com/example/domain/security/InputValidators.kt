package com.example.domain.security

object InputValidators {
  private val EMAIL_REGEX =
    Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

  fun isValidEmail(email: String): Boolean {
    return EMAIL_REGEX.matches(email.trim())
  }

  fun isValidPassword(password: String): Boolean {
    if (password.length < 8) return false
    val hasLetter = password.any { it.isLetter() }
    val hasDigit = password.any { it.isDigit() }
    return hasLetter && hasDigit
  }

  fun normalizeDigits(value: String?): String? {
    val digits = value?.filter { it.isDigit() }?.takeIf { it.isNotBlank() }
    return digits
  }

  /**
   * Validates Brazilian CPF (11 digits + Mod-11 check digits).
   */
  fun isValidCpf(rawCpf: String): Boolean {
    val digits = rawCpf.filter { it.isDigit() }
    if (digits.length != 11) return false
    if (digits.all { it == digits[0] }) return false

    val nums = digits.map { it - '0' }
    val firstSum = (0 until 9).sumOf { i -> nums[i] * (10 - i) }
    val firstRem = (firstSum * 10) % 11
    val firstDigit = if (firstRem == 10) 0 else firstRem
    if (nums[9] != firstDigit) return false

    val secondSum = (0 until 10).sumOf { i -> nums[i] * (11 - i) }
    val secondRem = (secondSum * 10) % 11
    val secondDigit = if (secondRem == 10) 0 else secondRem
    return nums[10] == secondDigit
  }

  /**
   * Validates Brazilian CNS (Cartão Nacional de Saúde - 15 digits).
   */
  fun isValidCns(rawCns: String): Boolean {
    val digits = rawCns.filter { it.isDigit() }
    if (digits.length != 15) return false
    val first = digits[0]
    if (first == '1' || first == '2') {
      val pis = digits.substring(0, 11)
      val sum = (0 until 11).sumOf { i -> (pis[i] - '0') * (15 - i) }
      var dv = 11 - (sum % 11)
      if (dv == 11) dv = 0
      val expected =
        if (dv == 10) {
          val adjSum = sum + 2
          var adjDv = 11 - (adjSum % 11)
          if (adjDv == 11) adjDv = 0
          "${pis}001$adjDv"
        } else {
          "${pis}000$dv"
        }
      return digits == expected
    }
    if (first == '7' || first == '8' || first == '9') {
      val sum = (0 until 15).sumOf { i -> (digits[i] - '0') * (15 - i) }
      return sum % 11 == 0
    }
    return false
  }

  fun maskCpf(digits: String?): String? {
    val clean = digits?.filter { it.isDigit() } ?: return null
    if (clean.length != 11) return null
    return "***.${clean.substring(3, 6)}.${clean.substring(6, 9)}-**"
  }

  fun maskCns(digits: String?): String? {
    val clean = digits?.filter { it.isDigit() } ?: return null
    if (clean.length != 15) return null
    return "${clean.take(3)} **** **** ${clean.takeLast(4)}"
  }
}
