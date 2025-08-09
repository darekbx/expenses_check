package com.darekbx.expensescheck.data

import androidx.room.TypeConverter
import java.math.BigDecimal

class AmountConverter {

    @TypeConverter
    fun fromBigDecimal(value: BigDecimal): String = value.toPlainString()

    @TypeConverter
    fun toBigDecimal(value: String): BigDecimal = value.toBigDecimal()
}
