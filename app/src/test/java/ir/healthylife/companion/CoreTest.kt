package ir.healthylife.companion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CoreTest {
    private fun log(
        back: Int = 0, leg: Int = 0, numb: Boolean = false, weak: Boolean = false,
        worse: Boolean = false, red: Boolean = false,
    ) = DailyLog("2026-01-01", backPain = back, legPain = leg, numbness = numb, weakness = weak,
        worseAfterActivity = worse, redFlag = red, checkedIn = true)

    @Test fun redFlagIsEmergency() {
        val a = SafetyEngine.assess(log(red = true))
        assertEquals(Level.EMERGENCY, a.level)
        assertEquals(0, SafetyEngine.walkMinutes(10, a))
    }

    @Test fun neuroSymptomsStopActivity() {
        assertEquals(Level.STOP, SafetyEngine.assess(log(numb = true)).level)
        assertEquals(Level.STOP, SafetyEngine.assess(log(weak = true)).level)
    }

    @Test fun highPainStops() {
        assertEquals(Level.STOP, SafetyEngine.assess(log(back = 8)).level)
        assertEquals(Level.STOP, SafetyEngine.assess(log(worse = true)).level)
    }

    @Test fun moderatePainReducesWalking() {
        val a = SafetyEngine.assess(log(back = 6))
        assertEquals(Level.REDUCE, a.level)
        assertEquals(5, SafetyEngine.walkMinutes(10, a))
    }

    @Test fun engineNeverIncreasesActivity() {
        listOf(log(), log(back = 2), log(back = 4), log(leg = 5)).forEach {
            assertTrue(SafetyEngine.assess(it).walkFactor <= 1.0)
        }
    }

    @Test fun noCheckInMeansNoRestriction() {
        assertEquals(Level.OK, SafetyEngine.assess(null).level)
    }

    @Test fun lockedExercisesHiddenUntilApproved() {
        assertTrue(Exercises.unlocked(false).none { it.needsClinician })
        assertTrue(Exercises.unlocked(true).any { it.needsClinician })
    }

    @Test fun bmiIsCorrect() {
        assertEquals(37.55f, Nutrition.bmi(115f, 175), 0.05f)
    }

    @Test fun targetsAreConservative() {
        val p = Profile()
        val t = Nutrition.targets(p, 115f, emptyList(), LocalDate.of(2026, 1, 1))
        assertTrue(t.kcal in 1500..2300)
        assertTrue(t.protein > 80)
    }

    @Test fun losingTooFastRaisesCalories() {
        val p = Profile()
        val today = LocalDate.of(2026, 1, 22)
        val base = Nutrition.targets(p, 112f, emptyList(), today)
        val fast = Nutrition.targets(
            p, 112f,
            listOf(WeightEntry("2026-01-01", 118f), WeightEntry("2026-01-22", 112f)), today,
        )
        assertTrue(fast.kcal > base.kcal)
    }

    @Test fun mealPlanHasAllMealsAndShoppingList() {
        val plan = Nutrition.planFor(LocalDate.of(2026, 1, 1))
        assertEquals(MEALS.toSet(), plan.keys)
        assertTrue(Nutrition.shoppingList(LocalDate.of(2026, 1, 1)).isNotEmpty())
    }

    @Test fun jalaliConversion() {
        assertEquals(Triple(1403, 1, 1), Jalali.convert(LocalDate.of(2024, 3, 20)))
    }
}
