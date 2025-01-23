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

                // MARKERS
                {"CollectionUnavailableMarker", "بعض المجموعات غير متوفرة"},
                {"DeleteNoteMarker", "الملاحظة المحذوفة"},
                {"AddNoteMarker", "ملاحظة مضافة"},
                {"ChangedNoteCollectionMarker", "مجموعة الملاحظات التي تم تغييرها"},

                // ERRORS
                {"NoCollectionError", "ليس لديك أي مجموعات.\nتم إنشاء مجموعة افتراضية."},
                {"MetaDataNotFoundError", "المجموعة التي تعمل عليها اختفت بطريقة غامضة من رادارنا.\nلنحاول حل المشكلة. ربما تساعدك المجموعة الافتراضية."},
                {"ReadConfigError", "حدث خطأ أثناء الحصول على التفضيلات والتكوين.\n لا نعرف السبب بالضبط."},
                {"WriteConfigError", "حدث خطأ أثناء حفظ التفضيلات والتكوين.\nلا نعرف السبب بالضبط."},
                {"DeleteCollectionAlert", "سيتم حذف الإشارة إلى المجموعة.\nهل تريد المتابعة؟"},
                {"DeleteCollectionError", "\nمع ذلك، سيتم تنفيذ هذا الإجراء على جانب العميل."},
                {"SaveCollectionError", "من المحتمل أن عنوان URL غير صحيح تمامًا.\nهذا غريب لأننا لن نسمح بذلك.\nجرب عنوان URL آخر."},
                {"CloseCollectionsAlert", "هناك مجموعات غير محفوظة.\nإذا أغلقت الآن، سيتم فقد التغييرات.\nهل تريد المتابعة؟"},
                {"DeleteNoteConfirmation", "هل أنت متأكد من حذف هذه الملاحظة؟"},
                {"400 BAD_REQUEST \"The note has an empty name\"", "لا يمكن أن تحتوي الملاحظة على اسم فارغ"},
                {"403 FORBIDDEN \"A note with the specified name already exists\"", "ملاحظة بهذا الاسم موجودة بالفعل"},
                {"ConnectionError", "لا يمكن الوصول إلى الخادم في الوقت الحالي."},
                {"ConnectionErrorShort", "لا يمكن الوصول إلى الخادم"}

                // END OF MATERIAL TO LOCALIZE
        };
    }
}
