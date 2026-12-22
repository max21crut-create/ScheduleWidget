
package com.example.schedulewidget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class ScheduleWidgetProvider extends AppWidgetProvider {

    // Правильный порядок дней Android Calendar
    private static final String[] DAYS = {
        "",
        "ВОСКРЕСЕНЬЕ",
        "ПОНЕДЕЛЬНИК",
        "ВТОРНИК",
        "СРЕДА",
        "ЧЕТВЕРГ",
        "ПЯТНИЦА",
        "СУББОТА"
    };

    private static class Slot {
        final int start, end;
        final String subject;

        Slot(String s, String e, String subject) {
            this.start = minutes(s);
            this.end = minutes(e);
            this.subject = subject;
        }
    }

    private static int minutes(String time) {
        String[] p = time.split(":");
        return Integer.parseInt(p[0]) * 60
                + Integer.parseInt(p[1]);
    }

    private static Slot[] monday() {
        return new Slot[] {
            new Slot("08:30","09:10","Линейка, разговоры о важном"),
            new Slot("09:20","10:05","Математика"),
            new Slot("10:25","11:10","Русский язык")
        };
    }

    private static Slot[] tueFri(int day) {
        String[] times = {
            "08:30","09:15","09:25","10:10",
            "10:30","11:15","11:35","12:20",
            "12:40","13:25","13:35","14:20",
            "14:30","15:15","15:25","16:10",
            "16:20","17:05","17:15","18:00",
            "18:10","18:55","19:05","19:50"
        };

        String[] subjects;

        switch (day) {
            case 3:
                subjects = new String[]{
                    "Биология", "Иностранный язык",
                    "Русский язык", "Физическая культура"
                };
                break;

            case 4:
                subjects = new String[]{
                    "", "", "Физика",                   
                    "Математика", "Математика", "Биология"
                };
                break;

            case 5:
                subjects = new String[]{
                    "География", "Физическая культура"
                };
                break;

            default:
                subjects = new String[]{
                    "Математика", "Математика", "История"
                };
                break;
        }

        Slot[] slots = new Slot[12];

        for (int i = 0; i < 12; i++) {
            String subject = i / 2 < subjects.length
                    ? subjects[i / 2] : "";

            slots[i] = new Slot(
                    times[i * 2],
                    times[i * 2 + 1],
                    subject
            );
        }

        return slots;
    }

    private static Slot[] saturday() {
        String[] starts = {
            "08:30","09:40","10:50","12:20",
            "13:30","14:40","15:50"
        };

        String[] ends = {
            "09:30","10:40","11:50","13:20",
            "14:30","15:40","16:50"
        };

        String[] subjects = {
            "География", "Консультация",
            "Физическая культура", "", "", "", ""
        };

        Slot[] slots = new Slot[7];

        for (int i = 0; i < 7; i++) {
            slots[i] = new Slot(
                    starts[i], ends[i], subjects[i]
            );
        }

        return slots;
    }

    private static String time(int m) {
        return String.format(
                Locale.getDefault(),
                "%02d:%02d",
                m / 60,
                m % 60
        );
    }

    private static void updateOne(
            Context context,
            AppWidgetManager manager,
            int id
    ) {
        Calendar c = Calendar.getInstance();

        int day = c.get(Calendar.DAY_OF_WEEK);
        int now = c.get(Calendar.HOUR_OF_DAY) * 60
                + c.get(Calendar.MINUTE);

        RemoteViews v = new RemoteViews(
                context.getPackageName(),
                R.layout.widget_schedule
        );

        String date = new SimpleDateFormat(
                "d MMMM",
                new Locale("ru")
        ).format(c.getTime());

        v.setTextViewText(
                R.id.day,
                "📅 " + DAYS[day] + " • " + date
        );

        if (day == Calendar.SUNDAY) {
            v.setTextViewText(
                    R.id.current,
                    "🌴 Сегодня занятий нет"
            );
            v.setTextViewText(
                    R.id.next,
                    "✨ Хорошего отдыха!"
            );

        } else {
            Slot[] slots =
                    day == Calendar.MONDAY ? monday()
                    : day == Calendar.SATURDAY ? saturday()
                    : tueFri(day);

            Slot current = null;
            Slot next = null;

            for (Slot s : slots) {
                if (s.subject.length() == 0) continue;

                if (now >= s.start && now < s.end) {
                    current = s;
                    break;
                }

                if (s.start > now && next == null) {
                    next = s;
                }
            }

            if (current != null) {
                v.setTextViewText(
                        R.id.current,
                        "📚 СЕЙЧАС\n"
                        + current.subject + "\n"
                        + "🕒 " + time(current.start)
                        + "–" + time(current.end)
                );

                v.setTextViewText(
                        R.id.next,
                        next == null
                        ? "🏠 ВСЁ, ДОМОЙ!"
                        : "➡️ Далее: " + next.subject
                          + " · " + time(next.start)
                );

            } else if (next != null) {
                v.setTextViewText(
                        R.id.current,
                        "⏳ СЛЕДУЮЩАЯ ПАРА\n"
                        + next.subject + "\n"
                        + "🕒 " + time(next.start)
                        + "–" + time(next.end)
                );

                v.setTextViewText(
                        R.id.next,
                        "☕ Скоро начнётся!"
                );

            } else {
                v.setTextViewText(
                        R.id.current,
                        "🎉 ВСЁ, ДОМОЙ!"
                );

                v.setTextViewText(
                        R.id.next,
                        "🏡 На сегодня занятий больше нет"
                );
            }
        }

        manager.updateAppWidget(id, v);
    }

    @Override
    public void onUpdate(
            Context context,
            AppWidgetManager manager,
            int[] ids
    ) {
        for (int id : ids) {
            updateOne(context, manager, id);
        }
    }

    @Override
    public void onReceive(
            Context context,
            android.content.Intent intent
    ) {
        super.onReceive(context, intent);

        if (IntentActions.isRefresh(intent.getAction())) {
            AppWidgetManager manager =
                    AppWidgetManager.getInstance(context);

            int[] ids = manager.getAppWidgetIds(
                    new android.content.ComponentName(
                            context,
                            ScheduleWidgetProvider.class
                    )
            );

            onUpdate(context, manager, ids);
        }
    }

    private static class IntentActions {
        static boolean isRefresh(String action) {
            return "android.intent.action.DATE_CHANGED".equals(action)
                    || "android.intent.action.TIME_SET".equals(action)
                    || "android.intent.action.TIMEZONE_CHANGED".equals(action);
        }
    }
}
