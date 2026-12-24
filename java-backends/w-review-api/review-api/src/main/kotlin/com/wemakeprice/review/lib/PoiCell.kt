package com.wemakeprice.review.lib

import com.wemakeprice.review.core.exception.ReviewDataAccessException
import org.apache.poi.ss.usermodel.Cell
import org.apache.poi.ss.usermodel.CellType
import java.math.BigInteger
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.round

fun Cell.getBigIntegerValue(): BigInteger = when (cellTypeEnum) {
    CellType.NUMERIC -> round(numericCellValue).toBigDecimal().toBigInteger()
    CellType.STRING  -> stringCellValue.toBigInteger()
    else             -> throw ReviewDataAccessException("unsupported cellType: ${cellTypeEnum.name}")
}

fun Cell.getLongValue(): Long = when (cellTypeEnum) {
    CellType.NUMERIC -> round(numericCellValue).toLong()
    CellType.STRING  -> stringCellValue.toLong()
    else             -> throw ReviewDataAccessException("unsupported cellType: ${cellTypeEnum.name}")
}

fun Cell.getIntValue(): Int = when (cellTypeEnum) {
    CellType.NUMERIC -> round(numericCellValue).toInt()
    CellType.STRING  -> stringCellValue.toInt()
    else             -> throw ReviewDataAccessException("unsupported cellType: ${cellTypeEnum.name}")
}

fun Cell.getLocalDateValue(): LocalDate = when (cellTypeEnum) {
    CellType.NUMERIC -> dateCellValue.toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
    CellType.STRING  -> LocalDate.parse(stringCellValue)
    else             -> throw ReviewDataAccessException("unsupported cellType:  ${cellTypeEnum.name}")
}