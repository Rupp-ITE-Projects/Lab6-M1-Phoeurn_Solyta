package com.example.hooligan.data

import com.example.hooligan.Expense
import kotlinx.serialization.Serializable
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Serializable
data class ExpenseDto(
    val id: String,
    val amount: Double,
    val currency: String,
    val category: String,
    val remark: String? = null,
    val createdDate: String
)

fun ExpenseDto.toExpense(): Expense = Expense(
    id = id,
    amount = amount,
    currency = currency,
    category = category,
    date = OffsetDateTime.parse(createdDate).toLocalDate(),
    remark = remark
)

fun Expense.toDto(): ExpenseDto = ExpenseDto(
    id = id,
    amount = amount,
    currency = currency,
    category = category,
    remark = remark,
    createdDate = OffsetDateTime.of(date, LocalTime.MIDNIGHT, ZoneOffset.UTC)
        .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
)
