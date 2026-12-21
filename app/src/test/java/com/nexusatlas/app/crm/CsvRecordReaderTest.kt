package com.nexusatlas.app.crm
import java.io.BufferedReader
import java.io.StringReader
import org.junit.Assert.assertEquals
import org.junit.Test
class CsvRecordReaderTest{
 @Test fun readsQuotedCommasAndEscapedQuotes(){
  val csv=CsvRecordReader(BufferedReader(StringReader("nome,email\\n\"Silva, Ana\",ana@example.com\\n\"João \"\"Jota\"\"\",joao@example.com\\n")))
  assertEquals(listOf("nome","email"),csv.nextRecord())
  assertEquals(listOf("Silva, Ana","ana@example.com"),csv.nextRecord())
  assertEquals(listOf("João \"Jota\"","joao@example.com"),csv.nextRecord())
 }
 @Test fun readsMultilineQuotedFields(){
  val csv=CsvRecordReader(BufferedReader(StringReader("name,notes\\nAna,\"linha 1\\nlinha 2\"\\n")))
  csv.nextRecord()
  assertEquals(listOf("Ana","linha 1\\nlinha 2"),csv.nextRecord())
 }
}
