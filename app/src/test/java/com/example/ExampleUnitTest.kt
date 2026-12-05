package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun soundPacks_areDistinctAndSwitchCleanly() {
    val packs = com.example.audio.SoundPackPreset.entries
    assertEquals(5, packs.size)
    assertEquals(5, packs.map { it.id }.toSet().size)
    assertEquals(5, packs.map { it.label }.toSet().size)

    com.example.audio.SoundEffectEngine.setSoundPack("arcade")
    assertEquals(com.example.audio.SoundPackPreset.ARCADE, com.example.audio.SoundEffectEngine.currentPack)
    com.example.audio.SoundEffectEngine.setSoundPack("wood")
    assertEquals(com.example.audio.SoundPackPreset.WOOD, com.example.audio.SoundEffectEngine.currentPack)
    com.example.audio.SoundEffectEngine.setSoundPack("crystal")
    assertEquals(com.example.audio.SoundPackPreset.CRYSTAL, com.example.audio.SoundEffectEngine.currentPack)
  }
}
