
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
                        ? "🏁 Последняя пара — после неё домой!"
                        : "➡️ Далее: " + next.subject
                          + " · " + time(next.start)
                );

            } else if (next != null) {
                v.setTextViewText(
                        R.id.current,
                        "☕ ПЕРЕМЕНА\n"
                        + "До следующей пары:\n"
                        + next.subject
                );

                v.setTextViewText(
                        R.id.next,
                        "🕒 Начало: " + time(next.start)
                );

            } else {
                v.setTextViewText(
                        R.id.current,
                        "🏠 ВСЁ, ДОМОЙ!"
                );

                v.setTextViewText(
                        R.id.next,
                        "🏡 На сегодня занятий больше нет"
                );
            }
