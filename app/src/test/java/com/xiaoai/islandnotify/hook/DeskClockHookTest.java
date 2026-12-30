package com.xiaoai.islandnotify.hook;

import com.xiaoai.islandnotify.hook.DeskClockHook.AlarmRow;

import org.junit.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class DeskClockHookTest {
    @Test public void allMatchingRulesRunOncePerFutureMinuteAcrossBothPeriods() throws Exception {
        Map<Integer, String> planned = new LinkedHashMap<>();
        DeskClockHook.collectRules(planned, """
                [{"sec":1,"hour":6,"minute":0}, {"sec":1,"hour":6,"minute":15},
                 {"sec":1,"hour":6,"minute":30}, {"sec":1,"hour":6,"minute":30},
                 {"sec":1,"hour":7,"minute":0}, {"sec":2,"hour":7,"minute":30},
                 {"sec":1,"hour":24,"minute":0}, {"sec":1,"hour":8,"minute":60}, null]
                """, 1, "数学", 375);
        DeskClockHook.collectRules(planned, """
                [{"sec":5,"hour":7,"minute":0}, {"sec":5,"hour":12,"minute":15},
                 {"sec":5,"hour":12,"minute":30}]
                """, 5, "物理", 375);
        assertEquals(Map.of(390, "课程表超级岛：数学", 420, "课程表超级岛：数学",
                735, "课程表超级岛：物理", 750, "课程表超级岛：物理"), planned);
    }

    @Test public void legacyLabelsNeedRecordedIdsAndUserEditsOverrideStaleIds() {
        Set<Long> recorded = Set.of(1L);
        for (String label : List.of("课表提醒：数学", "课程提醒：数学")) {
            assertTrue(new AlarmRow(1, 420, label).isModuleAlarm(recorded));
            assertFalse(new AlarmRow(2, 420, label).isModuleAlarm(recorded));
        }
        assertFalse(new AlarmRow(1, 420, "上班").isModuleAlarm(recorded));
        assertFalse(new AlarmRow(1, 420, "").isModuleAlarm(recorded));
        assertTrue(new AlarmRow(1, 420, null).isModuleAlarm(recorded));
        assertFalse(new AlarmRow(2, 420, null).isModuleAlarm(recorded));
        assertTrue(new AlarmRow(2, 420, "课程表超级岛：数学").isModuleAlarm(recorded));
    }

    @Test public void failedDeletionRetainsIdAndBlocksOnlyThatMinute() {
        List<AlarmRow> before = List.of(new AlarmRow(1, 420, "课程提醒：数学"),
                new AlarmRow(2, 450, "课程表超级岛：数学"), new AlarmRow(3, 450, "通勤"));
        Map<Integer, String> planned = new LinkedHashMap<>();
        planned.put(420, "课程表超级岛：数学");
        planned.put(450, "课程表超级岛：数学");
        List<Long> failed = new ArrayList<>();
        List<Long> deleted = new ArrayList<>();
        Set<Long> existing = DeskClockHook.clearPreviousAlarms(before, Set.of(1L), planned, failed, id -> {
            deleted.add(id);
            return id != 1;
        });
        assertEquals(List.of(1L, 2L), deleted);
        assertEquals(List.of(1L), failed);
        assertEquals(Set.of(1L, 3L), existing);
        assertEquals(Set.of(450), planned.keySet());
    }

    @Test public void lookupExcludesPersonalAlarmsEvenAtIdenticalTimes() {
        Set<Long> existing = Set.of(10L);
        Map<Integer, String> planned = Map.of(420, "课程表超级岛：数学");
        assertFalse(new AlarmRow(10, 420, null).isNewlyCreated(existing, planned));
        assertFalse(new AlarmRow(11, 420, "起床").isNewlyCreated(existing, planned));
        assertFalse(new AlarmRow(12, 420, "").isNewlyCreated(existing, planned));
        assertFalse(new AlarmRow(13, 450, "课程表超级岛：数学").isNewlyCreated(existing, planned));
        assertTrue(new AlarmRow(14, 420, "课程表超级岛：数学").isNewlyCreated(existing, planned));
        assertTrue(new AlarmRow(15, 420, null).isNewlyCreated(existing, planned));
    }
}
