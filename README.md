# ЛР5 (Java). Варіант 7 - Відвідування занять (на основі моделі ЛР3)

Модель з ЛР3: Student, Course, AttendanceJournal, AttendanceRecord, Validation.
Нове: AttendanceDataManager («Клас 2») та Program («Клас 3»). «Клас 1» - AttendanceRecord.

Формат файлу (роздільник `;`, UTF-8): `код_дисципліни;назва;ПІБ;дата;пара;годин;виправдано;причина`.
Приклад: `sample_journal.txt`.

Запуск: `javac -d out src/attendance/*.java && java -cp out attendance.Program`
