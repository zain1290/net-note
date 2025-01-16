package client.languages;

import java.util.ListResourceBundle;

public class sa extends ListResourceBundle {
    protected Object[][] getContents() {
        return new Object[][] {
                // LOCALIZE THE SECOND STRING OF EACH ARRAY (e.g., "OK")
                {"Flag", "\uD83C\uDDF8\uD83C\uDDE6"}, // Saudi Arabia Flag 🇸🇦

                {"NotesLabel", "ملاحظات"},
                {"CollectionsLabel", "المجموعات"},
                {"DefaultCollectionLabel", "المجموعة الافتراضية"},
                {"EditCollectionsLabel", "تحرير المجموعات"},
                {"TitleLabel", "العنوان"},
                {"ServerLabel", "الخادم"},
                {"CollectionLabel", "المجموعة"},
                {"MakeDefaultLabel", "تعيين كافتراضي"},
                {"SaveLabel", "حفظ"},
                {"ApplyExitLabel", "حفظ وإغلاق"},
                {"AllLabel", "الكل"},
                {"NameOfNoteLabel", "اسم الملاحظة"},
                {"CancelLabel", "إلغاء"},
                {"OKLabel", "موافق"},
                {"AddedFilesLabel", ":الملفات المضافة"},

                // ERRORS
                {"NoCollectionError", "ليس لديك أي مجموعات.\nتم إنشاء مجموعة افتراضية."},
                {"MetaDataNotFoundError", "المجموعة التي تعمل عليها اختفت بطريقة غامضة من رادارنا.\nلنحاول حل المشكلة. ربما تساعدك المجموعة الافتراضية."},
                {"ReadCollectionError", "حدث خطأ أثناء استرداد مجموعاتك.\nلسنا متأكدين من السبب."},
                {"WriteCollectionError", "حدث خطأ أثناء حفظ مجموعاتك.\nلسنا متأكدين من السبب."},
                {"DeleteCollectionAlert", "سيتم حذف الإشارة إلى المجموعة.\nهل تريد المتابعة؟"},
                {"DeleteCollectionError", "\nمع ذلك، سيتم تنفيذ هذا الإجراء على جانب العميل."},
                {"SaveCollectionError", "من المحتمل أن عنوان URL غير صحيح تمامًا.\nهذا غريب لأننا لن نسمح بذلك.\nجرب عنوان URL آخر."},
                {"CloseCollectionsAlert", "هناك مجموعات غير محفوظة.\nإذا أغلقت الآن، سيتم فقد التغييرات.\nهل تريد المتابعة؟"}

                // END OF MATERIAL TO LOCALIZE
        };
    }
}
