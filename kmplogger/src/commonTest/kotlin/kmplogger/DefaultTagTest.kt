package kmplogger

import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultTagTest {
  @Test
  fun simpleNameWithoutPackage() {
    assertEquals("Foo", defaultTag("com.example.Foo"))
    assertEquals("Foo", defaultTag("Foo"))
  }

  @Test
  fun stripsAnonymousSuffixes() {
    assertEquals("Foo", defaultTag("com.example.Foo\$1"))
    assertEquals("Foo", defaultTag("com.example.Foo\$1\$2"))
  }

  @Test
  fun keepsNestedClassName() {
    assertEquals("Outer\$Inner", defaultTag("com.example.Outer\$Inner"))
    assertEquals("Outer\$Inner", defaultTag("com.example.Outer\$Inner\$1"))
  }

  @Test
  fun stripsLambdaClasses() {
    assertEquals("Foo", defaultTag("com.example.Foo\$\$Lambda\$12/0x0000000800c03000"))
    assertEquals("Foo", defaultTag("com.example.Foo\$\$Lambda"))
    assertEquals("Foo", defaultTag("com.example.Foo\$\$ExternalSyntheticLambda0"))
    assertEquals("Foo\$run", defaultTag("com.example.Foo\$run\$1"))
  }

  @Test
  fun stripsSamLambdaClasses() {
    assertEquals("Foo\$bar", defaultTag("com.example.Foo\$bar\$\$inlined\$sam\$i\$java_lang_Runnable\$0"))
    assertEquals("Foo", defaultTag("com.example.Foo\$sam\$java_lang_Runnable\$0"))
  }
}
