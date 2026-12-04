
package com.faceapp.teacher

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TeacherDB(context: android.content.Context) :
    SQLiteOpenHelper(context, "teacher_school.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE records (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                type TEXT,
                teacher TEXT,
                className TEXT,
                subject TEXT,
                student TEXT,
                title TEXT,
                value TEXT,
                description TEXT,
                date TEXT
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
}

class MainActivity : Activity() {

    private lateinit var db: TeacherDB
    private lateinit var root: LinearLayout
    private var teacherName = ""
    private var teacherCode = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = TeacherDB(this)

        val prefs = getSharedPreferences("teacher", MODE_PRIVATE)
        teacherName = prefs.getString("name", "") ?: ""
        teacherCode = prefs.getString("code", "") ?: ""

        if (teacherName.isNotEmpty() && teacherCode.isNotEmpty()) {
            showHome()
        } else {
            showLogin()
        }
    }

    private fun page(title: String) {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 20, 22, 20)
            setBackgroundColor(Color.WHITE)
        }

        root.addView(TextView(this).apply {
            text = title
            textSize = 23f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(25, 55, 90))
            setPadding(0, 12, 0, 25)
        })

        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)
    }

    private fun field(hint: String): EditText {
        val input = EditText(this)
        input.hint = hint
        input.textSize = 16f
        input.setPadding(12, 8, 12, 8)
        root.addView(input)
        return input
    }

    private fun button(text: String, action: () -> Unit) {
        val b = Button(this)
        b.text = text
        b.textSize = 15f
        b.setOnClickListener { action() }
        root.addView(b)
    }

    private fun label(text: String) {
        root.addView(TextView(this).apply {
            this.text = text
            textSize = 16f
            setTextColor(Color.DKGRAY)
            setPadding(4, 12, 4, 6)
        })
    }

    private fun message(text: String) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show()
    }

    private fun showLogin() {
        page("سامانه آموزشی معلم")
        label("ورود به حساب معلم")

        val first = field("نام و نام خانوادگی معلم")
        val code = field("کد اختصاصی معلم")

        button("ورود به برنامه") {
            val name = first.text.toString().trim()
            val teacherId = code.text.toString().trim()

            if (name.isEmpty() || teacherId.isEmpty()) {
                message("نام و کد اختصاصی را وارد کن")
            } else {
                teacherName = name
                teacherCode = teacherId

                getSharedPreferences("teacher", MODE_PRIVATE)
                    .edit()
                    .putString("name", name)
                    .putString("code", teacherId)
                    .apply()

                showHome()
            }
        }

        label("توجه: اعتبارسنجی آنلاین کد معلم در مرحله اتصال به مدیریت فعال می‌شود.")
    }

    private fun showHome() {
        page("پنل آموزشی معلم")

        label("خوش آمدید: $teacherName")
        label("کد معلم: $teacherCode")

        button("حضور و غیاب دانش‌آموزان") {
            showRecordForm("حضور و غیاب")
        }

        button("ثبت نمره مستمر") {
            showRecordForm("نمره مستمر")
        }

        button("ثبت نمره عملی") {
            showRecordForm("نمره عملی")
        }

        button("ثبت نمره کتبی") {
            showRecordForm("نمره کتبی")
        }

        button("ثبت نمره آزمایشی") {
            showRecordForm("نمره آزمایشی")
        }

        button("ثبت نمره نوبت اول") {
            showRecordForm("نمره نوبت اول")
        }

        button("ثبت نمره نوبت دوم") {
            showRecordForm("نمره نوبت دوم")
        }

        button("مدیریت امتحانات") {
            showRecordForm("امتحان")
        }

        button("ثبت فعالیت کلاسی") {
            showRecordForm("فعالیت کلاسی")
        }

        button("ثبت تکلیف و پروژه") {
            showRecordForm("تکلیف و پروژه")
        }

        button("سوابق و گزارش‌ها") {
            showReports()
        }

        button("ارسال اطلاعات به مدیریت") {
            message("اتصال آنلاین هنوز راه‌اندازی نشده است. اطلاعات فعلاً روی همین گوشی ذخیره می‌شوند.")
        }

        button("خروج از حساب") {
            getSharedPreferences("teacher", MODE_PRIVATE)
                .edit().clear().apply()
            teacherName = ""
            teacherCode = ""
            showLogin()
        }
    }

    private fun showRecordForm(type: String) {
        page(type)

        val className = field("نام کلاس - مثال: یازدهم کامپیوتر")
        val subject = field("نام درس")
        val student = field("نام و نام خانوادگی دانش‌آموز")
        val title = field("عنوان امتحان، فعالیت یا موضوع")

        var value: EditText? = null

        if (type.contains("نمره")) {
            value = field("نمره دانش‌آموز")
        }

        if (type == "حضور و غیاب") {
            label("وضعیت حضور")
        }

        val statusSpinner = Spinner(this)
        val options = when (type) {
            "حضور و غیاب" -> listOf(
                "حاضر", "غایب", "تأخیر", "غیبت موجه"
            )
            "امتحان" -> listOf(
                "کتبی", "عملی", "آزمایشی", "شفاهی", "پایانی"
            )
            "تکلیف و پروژه" -> listOf(
                "تکمیل شده", "تحویل نشده", "نیازمند اصلاح"
            )
            else -> listOf(
                "ثبت شده", "نیازمند بررسی"
            )
        }

        statusSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            options
        )

        root.addView(statusSpinner)

        val description = field("توضیحات تکمیلی")

        button("ذخیره اطلاعات") {
            val c = className.text.toString().trim()
            val s = subject.text.toString().trim()
            val st = student.text.toString().trim()
            val t = title.text.toString().trim()
            val v = value?.text.toString().trim()
            val d = description.text.toString().trim()

            if (c.isEmpty() || s.isEmpty() || st.isEmpty()) {
                message("نام کلاس، درس و دانش‌آموز الزامی است")
                return@button
            }

            if (value != null) {
                val score = v.toDoubleOrNull()
                if (score == null || score < 0 || score > 20) {
                    message("نمره باید عددی بین صفر تا ۲۰ باشد")
                    return@button
                }
            }

            saveRecord(
                type,
                c,
                s,
                st,
                t,
                if (value == null) statusSpinner.selectedItem.toString() else v,
                d
            )

            message("اطلاعات با موفقیت ذخیره شد")
            showHome()
        }

        button("بازگشت به صفحه اصلی") {
            showHome()
        }
    }

    private fun saveRecord(
        type: String,
        className: String,
        subject: String,
        student: String,
        title: String,
        value: String,
        description: String
    ) {
        val values = ContentValues().apply {
            put("type", type)
            put("teacher", teacherName)
            put("className", className)
            put("subject", subject)
            put("student", student)
            put("title", title)
            put("value", value)
            put("description", description)
            put(
                "date",
                SimpleDateFormat(
                    "yyyy/MM/dd HH:mm",
                    Locale.getDefault()
                ).format(Date())
            )
        }

        db.writableDatabase.insert("records", null, values)
    }

    private fun showReports() {
        page("سوابق ثبت‌شده")

        val cursor = db.readableDatabase.rawQuery(
            "SELECT id,type,className,subject,student,title,value,date FROM records ORDER BY id DESC",
            null
        )

        if (cursor.count == 0) {
            label("هنوز اطلاعاتی ثبت نشده است")
        } else {
            while (cursor.moveToNext()) {
                val id = cursor.getInt(0)
                val type = cursor.getString(1)
                val cls = cursor.getString(2)
                val subject = cursor.getString(3)
                val student = cursor.getString(4)
                val title = cursor.getString(5)
                val value = cursor.getString(6)
                val date = cursor.getString(7)

                val item = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(10, 12, 10, 12)
                    setBackgroundColor(Color.rgb(240, 244, 248))
                }

                item.addView(TextView(this).apply {
                    text = """
                        نوع: $type
                        کلاس: $cls
                        درس: $subject
                        دانش‌آموز: $student
                        عنوان: $title
                        نتیجه: $value
                        تاریخ: $date
                    """.trimIndent()
                    textSize = 15f
                    setTextColor(Color.BLACK)
                })

                val delete = Button(this).apply {
                    text = "حذف این مورد"
                    setOnClickListener {
                        android.app.AlertDialog.Builder(this@MainActivity)
                            .setTitle("حذف اطلاعات")
                            .setMessage("آیا از حذف این مورد مطمئن هستی؟")
                            .setPositiveButton("بله") { _, _ ->
                                db.writableDatabase.delete(
                                    "records",
                                    "id=?",
                                    arrayOf(id.toString())
                                )
                                showReports()
                            }
                            .setNegativeButton("خیر", null)
                            .show()
                    }
                }

                item.addView(delete)
                root.addView(item)
            }
        }

        cursor.close()

        button("بازگشت") {
            showHome()
        }
    }

    override fun onBackPressed() {
        showHome()
    }
}
