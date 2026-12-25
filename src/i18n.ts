import { LanguageCode } from './types';

export interface Translations {
  appName: string;
  navHome: string;
  navToday: string;
  navBloodPressure: string;
  navBloodSugar: string;
  navMedications: string;
  navSettings: string;
  homeLastBp: string;
  homeLastBs: string;
  homeNoMeasurements: string;
  homePulse: string;
  homeQuickActions: string;
  homeQuickStats: string;
  homeAddBp: string;
  homeAddBs: string;
  homeManageMeds: string;
  homeMedications: string;
  homeLowStock: string;
  homeLowStockAlert: string;
  homePurchaseNeeded: string;
  todayTitle: string;
  todayMedSchedule: string;
  todayNoScheduled: string;
  todayTaken: string;
  todayMarkTaken: string;
  todayUndo: string;
  todayMeasurements: string;
  bpTitle: string;
  bpAdd: string;
  bpEdit: string;
  bpSystolic: string;
  bpDiastolic: string;
  bpPulse: string;
  bpMeasurementTime: string;
  bpNote: string;
  bpNoteHint: string;
  bpMedNote: string;
  bpNoData: string;
  bpDeleteConfirm: string;
  bpCannotUndo: string;
  bpDeleteOld: string;
  bpDeleteDays: string;
  bpDays: string;
  bsTitle: string;
  bsAdd: string;
  bsEdit: string;
  bsGlucoseLevel: string;
  bsGlucoseHint: string;
  bsGlucoseUnit: string;
  bsNormalRange: string;
  bsMeasurementType: string;
  bsFasting: string;
  bsBeforeMeal: string;
  bsAfterMeal: string;
  bsRandom: string;
  bsNote: string;
  bsNoteHint: string;
  bsFoodNote: string;
  bsBreadUnits: string;
  bsMedNote: string;
  bsNoData: string;
  medTitle: string;
  medAdd: string;
  medEdit: string;
  medName: string;
  medNameHint: string;
  medDosage: string;
  medDosageHint: string;
  medTimesPerDay: string;
  medStock: string;
  medCurrentStock: string;
  medInStock: string;
  medLowThreshold: string;
  medAlertBelow: string;
  medPurchaseInterval: string;
  medReminderWhen: string;
  medPurchaseIn: string;
  medRemaining: string;
  medTimeToBuy: string;
  medReminders: string;
  medEnableReminders: string;
  medReminderTime: string;
  medNoData: string;
  medRefill: string;
  settingsTitle: string;
  settingsBpReminders: string;
  settingsSugarReminders: string;
  settingsEnableBp: string;
  settingsEnableSugar: string;
  settingsMeasurementsPerDay: string;
  settingsHowMany: string;
  settingsSetTimes: string;
  settingsMedAlerts: string;
  settingsLowStock: string;
  settingsPurchase: string;
  settingsAlertsInfo: string;
  settingsAppearance: string;
  settingsTheme: string;
  settingsThemeLight: string;
  settingsThemeDark: string;
  settingsThemeSystem: string;
  settingsBackground: string;
  settingsChooseBackground: string;
  settingsLanguage: string;
  settingsNotificationSound: string;
  soundDefault: string;
  soundChime: string;
  soundSilent: string;
  settingsBackup: string;
  settingsExportXml: string;
  settingsImportXml: string;
  settingsAbout: string;
  settingsVersion: string;
  settingsDescription: string;
  commonAdd: string;
  commonSave: string;
  commonCancel: string;
  commonDelete: string;
  commonEdit: string;
  commonSearch: string;
  commonAll: string;
  commonClear: string;
  commonTrend: string;
  commonTotal: string;
}

const en: Translations = {
  appName: 'Health Monitor',
  navHome: 'Home',
  navToday: 'Today',
  navBloodPressure: 'Blood Pressure',
  navBloodSugar: 'Blood Sugar',
  navMedications: 'Medications',
  navSettings: 'Settings',
  homeLastBp: 'Last BP Reading',
  homeLastBs: 'Last Blood Sugar',
  homeNoMeasurements: 'No measurements yet',
  homePulse: 'Pulse',
  homeQuickActions: 'Quick Actions',
  homeQuickStats: 'Quick Stats',
  homeAddBp: 'Add BP',
  homeAddBs: 'Add Sugar',
  homeManageMeds: 'Manage Meds',
  homeMedications: 'Medications',
  homeLowStock: 'low stock',
  homeLowStockAlert: 'Low Stock Alert',
  homePurchaseNeeded: 'Purchase Needed',
  todayTitle: 'Today',
  todayMedSchedule: 'Scheduled Medications',
  todayNoScheduled: 'No medications scheduled for today. Enable reminders on a medication to track daily doses.',
  todayTaken: 'Taken',
  todayMarkTaken: 'Mark taken',
  todayUndo: 'Undo',
  todayMeasurements: "Today's Measurements",
  bpTitle: 'Blood Pressure History',
  bpAdd: 'Add Blood Pressure',
  bpEdit: 'Edit Blood Pressure',
  bpSystolic: 'Systolic (Upper)',
  bpDiastolic: 'Diastolic (Lower)',
  bpPulse: 'Pulse',
  bpMeasurementTime: 'Measurement Time',
  bpNote: 'Note (optional)',
  bpNoteHint: 'e.g., Morning, After exercise',
  bpMedNote: 'Medication note (optional)',
  bpNoData: 'No measurements yet',
  bpDeleteConfirm: 'Are you sure you want to delete this measurement?',
  bpCannotUndo: 'This action cannot be undone!',
  bpDeleteOld: 'Delete Old Records',
  bpDeleteDays: 'Delete all measurements older than:',
  bpDays: 'Days',
  bsTitle: 'Blood Sugar History',
  bsAdd: 'Add Blood Sugar',
  bsEdit: 'Edit Blood Sugar',
  bsGlucoseLevel: 'Glucose Level',
  bsGlucoseHint: 'e.g., 5.5',
  bsGlucoseUnit: 'mmol/L',
  bsNormalRange: '4.0-7.0 normal range',
  bsMeasurementType: 'Measurement Type',
  bsFasting: 'Fasting',
  bsBeforeMeal: 'Before Meal',
  bsAfterMeal: 'After Meal',
  bsRandom: 'Random',
  bsNote: 'Note (optional)',
  bsNoteHint: 'e.g., Morning, Before breakfast',
  bsFoodNote: 'Food note (optional)',
  bsBreadUnits: 'Bread Units (XE)',
  bsMedNote: 'Medication note (optional)',
  bsNoData: 'No measurements yet',
  medTitle: 'Medications',
  medAdd: 'Add Medication',
  medEdit: 'Edit Medication',
  medName: 'Medication Name',
  medNameHint: 'e.g., Aspirin, Lisinopril',
  medDosage: 'Dosage',
  medDosageHint: 'e.g., 10mg, 2 drops, 1 tablet',
  medTimesPerDay: 'Times per Day',
  medStock: 'Stock Management',
  medCurrentStock: 'Current Stock',
  medInStock: 'In Stock',
  medLowThreshold: 'Low Stock Threshold',
  medAlertBelow: 'Alert when below this',
  medPurchaseInterval: 'Purchase Interval (Days)',
  medReminderWhen: 'Reminder when this many days pass',
  medPurchaseIn: 'Purchase in',
  medRemaining: 'remaining',
  medTimeToBuy: 'Time to buy!',
  medReminders: 'Reminders',
  medEnableReminders: 'Enable Reminders',
  medReminderTime: 'Time',
  medNoData: 'No medications added',
  medRefill: 'Bought today',
  settingsTitle: 'Settings',
  settingsBpReminders: 'Blood Pressure Reminders',
  settingsSugarReminders: 'Blood Sugar Reminders',
  settingsEnableBp: 'Enable BP Reminders',
  settingsEnableSugar: 'Enable Sugar Reminders',
  settingsMeasurementsPerDay: 'Measurements per Day',
  settingsHowMany: 'How many times per day',
  settingsSetTimes: 'Set reminder times',
  settingsMedAlerts: 'Medication Alerts',
  settingsLowStock: 'Low Stock Alerts',
  settingsPurchase: 'Purchase Reminders',
  settingsAlertsInfo: 'Alerts 5 days before purchase interval ends',
  settingsAppearance: 'Appearance',
  settingsTheme: 'Theme',
  settingsThemeLight: 'Light',
  settingsThemeDark: 'Dark',
  settingsThemeSystem: 'System',
  settingsBackground: 'Background',
  settingsChooseBackground: 'Choose Background',
  settingsLanguage: 'Language / Язык / Мова',
  settingsNotificationSound: 'Notification Sound',
  soundDefault: 'Default Alarm',
  soundChime: 'Gentle Chime',
  soundSilent: 'Silent',
  settingsBackup: 'Data Export & Import (XML)',
  settingsExportXml: 'Export XML Backup',
  settingsImportXml: 'Import XML Backup',
  settingsAbout: 'About',
  settingsVersion: 'Health Monitor v1.0',
  settingsDescription: 'Track blood pressure and manage medications',
  commonAdd: 'Add',
  commonSave: 'Save',
  commonCancel: 'Cancel',
  commonDelete: 'Delete',
  commonEdit: 'Edit',
  commonSearch: 'Search notes...',
  commonAll: 'All',
  commonClear: 'Clear',
  commonTrend: 'Trend',
  commonTotal: 'Total',
};

const ru: Translations = {
  ...en,
  appName: 'Монитор Здоровья',
  navHome: 'Главная',
  navToday: 'Сегодня',
  navBloodPressure: 'Давление',
  navBloodSugar: 'Сахар',
  navMedications: 'Лекарства',
  navSettings: 'Настройки',
  homeLastBp: 'Последнее измерение',
  homeLastBs: 'Последний сахар',
  homeNoMeasurements: 'Пока нет измерений',
  homePulse: 'Пульс',
  homeQuickActions: 'Быстрые действия',
  homeQuickStats: 'Быстрая статистика',
  homeAddBp: 'Измерить',
  homeAddBs: 'Сахар',
  homeManageMeds: 'Лекарства',
  homeMedications: 'Лекарства',
  homeLowStock: 'мало',
  homeLowStockAlert: 'Заканчиваются лекарства',
  homePurchaseNeeded: 'Пора купить',
  todayTitle: 'Сегодня',
  todayMedSchedule: 'График приёма лекарств',
  todayNoScheduled: 'На сегодня приём не запланирован. Включите напоминания у лекарства.',
  todayTaken: 'Принято',
  todayMarkTaken: 'Отметить',
  todayUndo: 'Отменить',
  todayMeasurements: 'Измерения за сегодня',
  bpTitle: 'История измерений',
  bpAdd: 'Добавить измерение',
  bpEdit: 'Редактировать измерение',
  bpSystolic: 'Верхнее (систолическое)',
  bpDiastolic: 'Нижнее (диастолическое)',
  bpPulse: 'Пульс',
  bpMeasurementTime: 'Время измерения',
  bpNote: 'Заметка (необязательно)',
  bpNoteHint: 'Например, Утро, После тренировки',
  bpNoData: 'Пока нет измерений',
  bpDeleteConfirm: 'Вы уверены, что хотите удалить это измерение?',
  bpCannotUndo: 'Это действие нельзя отменить!',
  bpDeleteOld: 'Удалить старые записи',
  bpDeleteDays: 'Удалить все измерения старше:',
  bpDays: 'Дней',
  bsTitle: 'Сахар в крови',
  bsAdd: 'Добавить сахар',
  bsEdit: 'Редактировать сахар',
  bsGlucoseLevel: 'Уровень глюкозы',
  bsGlucoseHint: 'Например, 5.5',
  bsGlucoseUnit: 'ммоль/л',
  bsNormalRange: 'Норма 4.0-7.0',
  bsMeasurementType: 'Тип измерения',
  bsFasting: 'Натощак',
  bsBeforeMeal: 'Перед едой',
  bsAfterMeal: 'После еды',
  bsRandom: 'Случайное',
  bsNote: 'Заметка (необязательно)',
  bsNoteHint: 'Например, Утро, Перед завтраком',
  bsFoodNote: 'Еда (необязательно)',
  bsBreadUnits: 'Хлебные единицы (ХЕ)',
  bsNoData: 'Пока нет измерений',
  medTitle: 'Лекарства',
  medAdd: 'Добавить лекарство',
  medEdit: 'Редактировать',
  medName: 'Название лекарства',
  medNameHint: 'Например, Аспирин, Лизиноприл',
  medDosage: 'Дозировка',
  medDosageHint: 'Например, 10мг, 2 капли, 1 таблетка',
  medTimesPerDay: 'Раз в день',
  medStock: 'Управление запасом',
  medCurrentStock: 'Текущий запас',
  medInStock: 'В наличии',
  medLowThreshold: 'Порог малого запаса',
  medAlertBelow: 'Уведомлять, когда меньше',
  medPurchaseInterval: 'Интервал покупки (дней)',
  medReminderWhen: 'Напоминать, когда пройдёт дней',
  medPurchaseIn: 'Купить через',
  medRemaining: 'осталось',
  medTimeToBuy: 'Пора купить!',
  medReminders: 'Напоминания',
  medEnableReminders: 'Включить напоминания',
  medReminderTime: 'Время',
  medNoData: 'Лекарства не добавлены',
  medRefill: 'Куплено сегодня',
  settingsTitle: 'Настройки',
  settingsBpReminders: 'Напоминания о давлении',
  settingsSugarReminders: 'Напоминания о сахаре',
  settingsEnableBp: 'Включить напоминания',
  settingsEnableSugar: 'Включить напоминания о сахаре',
  settingsMeasurementsPerDay: 'Измерений в день',
  settingsHowMany: 'Сколько раз в день измерять',
  settingsSetTimes: 'Установить время',
  settingsMedAlerts: 'Уведомления о лекарствах',
  settingsLowStock: 'Уведомлять о малом запасе',
  settingsPurchase: 'Напоминания о покупке',
  settingsAlertsInfo: 'Уведомлять за 5 дней до конца интервала',
  settingsAppearance: 'Внешний вид',
  settingsTheme: 'Тема',
  settingsThemeLight: 'Светлая',
  settingsThemeDark: 'Тёмная',
  settingsThemeSystem: 'Системная',
  settingsBackground: 'Фон',
  settingsChooseBackground: 'Выбрать фон',
  settingsNotificationSound: 'Звук уведомления',
  soundDefault: 'Стандартный будильник',
  soundSilent: 'Без звука',
  settingsBackup: 'Экспорт и импорт данных (XML)',
  settingsExportXml: 'Экспорт XML',
  settingsImportXml: 'Импорт XML',
  settingsAbout: 'О приложении',
  settingsVersion: 'Монитор Здоровья v1.0',
  settingsDescription: 'Контроль давления и учёт лекарств',
  commonAdd: 'Добавить',
  commonSave: 'Сохранить',
  commonCancel: 'Отмена',
  commonDelete: 'Удалить',
  commonEdit: 'Редактировать',
  commonSearch: 'Поиск по заметкам...',
  commonAll: 'Все',
};

const uk: Translations = {
  ...en,
  appName: "Монітор Здоров'я",
  navHome: 'Головна',
  navToday: 'Сьогодні',
  navBloodPressure: 'Тиск',
  navBloodSugar: 'Цукор',
  navMedications: 'Ліки',
  navSettings: 'Налаштування',
  homeLastBp: 'Останнє вимірювання',
  homeLastBs: 'Останній цукор',
  homeNoMeasurements: 'Поки немає вимірювань',
  homePulse: 'Пульс',
  homeQuickActions: 'Швидкі дії',
  homeQuickStats: 'Швидка статистика',
  homeAddBp: 'Виміряти',
  homeAddBs: 'Цукор',
  homeManageMeds: 'Ліки',
  homeMedications: 'Ліки',
  homeLowStock: 'мало',
  homeLowStockAlert: 'Закінчуються ліки',
  homePurchaseNeeded: 'Час купити',
  todayTitle: 'Сьогодні',
  todayMedSchedule: 'Графік прийому ліків',
  todayNoScheduled: 'На сьогодні прийом не заплановано. Увімкніть нагадування у ліків.',
  todayTaken: 'Прийнято',
  todayMarkTaken: 'Відмітити',
  todayUndo: 'Скасувати',
  todayMeasurements: 'Вимірювання за сьогодні',
  bpTitle: 'Історія вимірювань',
  bpAdd: 'Додати вимірювання',
  bpSystolic: 'Верхнє (систолічне)',
  bpDiastolic: 'Нижнє (діастолічне)',
  bpPulse: 'Пульс',
  bpMeasurementTime: 'Час вимірювання',
  bpNote: "Нотатка (необов'язково)",
  bpNoteHint: 'Наприклад, Ранок, Після тренування',
  bpNoData: 'Поки немає вимірювань',
  bpDeleteConfirm: 'Ви впевнені, що хочете видалити це вимірювання?',
  bpCannotUndo: 'Цю дію не можна скасувати!',
  bpDeleteOld: 'Видалити старі записи',
  bpDeleteDays: 'Видалити всі вимірювання старіше:',
  bpDays: 'Днів',
  bsTitle: 'Цукор в крові',
  bsAdd: 'Додати цукор',
  bsGlucoseLevel: 'Рівень глюкози',
  bsGlucoseHint: 'Наприклад, 5.5',
  bsGlucoseUnit: 'ммоль/л',
  bsNormalRange: 'Норма 4.0-7.0',
  bsMeasurementType: 'Тип вимірювання',
  bsFasting: 'Натщесерце',
  bsBeforeMeal: 'Перед їжею',
  bsAfterMeal: 'Після їжі',
  bsRandom: 'Випадкове',
  bsNote: "Нотатка (необов'язково)",
  bsNoteHint: 'Наприклад, Ранок, Перед сніданком',
  bsNoData: 'Поки немає вимірювань',
  medTitle: 'Ліки',
  medAdd: 'Додати ліки',
  medEdit: 'Редагувати',
  medName: 'Назва ліків',
  medNameHint: 'Наприклад, Аспірин, Лізіноприл',
  medDosage: 'Дозування',
  medDosageHint: 'Наприклад, 10мг, 2 краплі, 1 таблетка',
  medTimesPerDay: 'Разів на день',
  medStock: 'Управління запасом',
  medCurrentStock: 'Поточний запас',
  medInStock: 'В наявності',
  medLowThreshold: 'Поріг малого запасу',
  medAlertBelow: 'Повідомляти, коли менше',
  medPurchaseInterval: 'Інтервал покупки (днів)',
  medReminderWhen: 'Нагадувати, коли мине днів',
  medPurchaseIn: 'Купити через',
  medRemaining: 'залишилось',
  medTimeToBuy: 'Час купити!',
  medReminders: 'Нагадування',
  medEnableReminders: 'Увімкнути нагадування',
  medReminderTime: 'Час',
  medNoData: 'Ліки не додані',
  medRefill: 'Куплено сьогодні',
  settingsTitle: 'Налаштування',
  settingsBpReminders: 'Нагадування про тиск',
  settingsSugarReminders: 'Нагадування про цукор',
  settingsEnableBp: 'Увімкнути нагадування',
  settingsMeasurementsPerDay: 'Вимірювань на день',
  settingsHowMany: 'Скільки разів на день вимірювати',
  settingsSetTimes: 'Встановити час',
  settingsMedAlerts: 'Повідомлення про ліки',
  settingsLowStock: 'Повідомляти про малий запас',
  settingsPurchase: 'Нагадування про покупку',
  settingsAlertsInfo: 'Повідомляти за 5 днів до кінця інтервалу',
  settingsAppearance: 'Зовнішній вигляд',
  settingsTheme: 'Тема',
  settingsThemeLight: 'Світла',
  settingsThemeDark: 'Темна',
  settingsThemeSystem: 'Системна',
  settingsBackground: 'Фон',
  settingsChooseBackground: 'Вибрати фон',
  settingsNotificationSound: 'Звук сповіщення',
  soundDefault: 'Стандартний будильник',
  soundSilent: 'Без звуку',
  settingsBackup: 'Експорт та імпорт даних (XML)',
  settingsExportXml: 'Експорт XML',
  settingsImportXml: 'Імпорт XML',
  settingsAbout: 'Про додаток',
  settingsVersion: "Монітор Здоров'я v1.0",
  settingsDescription: 'Контроль тиску та облік ліків',
  commonAdd: 'Додати',
  commonSave: 'Зберегти',
  commonCancel: 'Скасувати',
  commonDelete: 'Видалити',
  commonEdit: 'Редагувати',
  commonSearch: 'Пошук...',
  commonAll: 'Всі',
};

const zh: Translations = {
  ...en,
  appName: '健康监测',
  navHome: '首页',
  navToday: '今天',
  navBloodPressure: '血压',
  navBloodSugar: '血糖',
  navMedications: '药物',
  navSettings: '设置',
  homeLastBp: '上次测量',
  homeLastBs: '上次血糖',
  homeNoMeasurements: '暂无测量记录',
  homePulse: '脉搏',
  homeQuickActions: '快速操作',
  homeQuickStats: '快速统计',
  homeAddBp: '测量血压',
  homeAddBs: '添加血糖',
  homeManageMeds: '管理药物',
  homeMedications: '药物',
  homeLowStock: '库存不足',
  homeLowStockAlert: '库存不足提醒',
  homePurchaseNeeded: '需要购买',
  todayTitle: '今天',
  todayMedSchedule: '今日服药计划',
  todayTaken: '已服用',
  todayMarkTaken: '标记已服',
  bpTitle: '测量历史',
  bpAdd: '添加血压',
  bpSystolic: '收缩压（高压）',
  bpDiastolic: '舒张压（低压）',
  bpPulse: '脉搏',
  bpMeasurementTime: '测量时间',
  bpNote: '备注（可选）',
  bpNoteHint: '例如：早晨、运动后',
  bpNoData: '暂无测量记录',
  bpDeleteConfirm: '确定要删除此测量记录吗？',
  bpCannotUndo: '此操作无法撤销！',
  bpDeleteOld: '删除旧记录',
  bpDeleteDays: '删除早于以下天数的所有测量：',
  bpDays: '天',
  bsTitle: '血糖历史',
  bsAdd: '添加血糖',
  bsGlucoseLevel: '血糖水平',
  bsGlucoseHint: '例如，5.5',
  bsNormalRange: '正常范围 4.0-7.0',
  bsMeasurementType: '测量类型',
  bsFasting: '空腹',
  bsBeforeMeal: '餐前',
  bsAfterMeal: '餐后',
  bsRandom: '随机',
  bsNote: '备注（可选）',
  bsNoteHint: '例如：早晨、早餐前',
  bsNoData: '暂无测量记录',
  medTitle: '药物',
  medAdd: '添加药物',
  medEdit: '编辑',
  medName: '药物名称',
  medNameHint: '例如：阿司匹林',
  medDosage: '剂量',
  medDosageHint: '例如：10mg，2 滴，1 片',
  medTimesPerDay: '每日次数',
  medStock: '库存管理',
  medCurrentStock: '当前库存',
  medInStock: '库存',
  medLowThreshold: '低库存阈值',
  medAlertBelow: '低于此值时提醒',
  medPurchaseInterval: '购买间隔（天）',
  medReminderWhen: '多少天后提醒购买',
  medPurchaseIn: '购买于',
  medRemaining: '剩余',
  medTimeToBuy: '该购买了！',
  medReminders: '提醒',
  medEnableReminders: '启用提醒',
  medReminderTime: '时间',
  medNoData: '未添加药物',
  settingsTitle: '设置',
  settingsBpReminders: '血压提醒',
  settingsSugarReminders: '血糖提醒',
  settingsEnableBp: '启用血压提醒',
  settingsMeasurementsPerDay: '每日测量次数',
  settingsHowMany: '每天测量多少次',
  settingsSetTimes: '设置提醒时间',
  settingsMedAlerts: '药物提醒',
  settingsLowStock: '低库存提醒',
  settingsPurchase: '购买提醒',
  settingsAlertsInfo: '在购买间隔结束前 5 天提醒',
  settingsAppearance: '外观',
  settingsTheme: '主题',
  settingsThemeLight: '浅色',
  settingsThemeDark: '深色',
  settingsThemeSystem: '系统',
  settingsBackground: '背景',
  settingsChooseBackground: '选择背景',
  settingsAbout: '关于',
  settingsVersion: '健康监测 v1.0',
  settingsDescription: '监测血压，管理药物',
  commonAdd: '添加',
  commonSave: '保存',
  commonCancel: '取消',
  commonDelete: '删除',
  commonEdit: '编辑',
  commonAll: '全部',
};

const ko: Translations = {
  ...en,
  appName: '건강 모니터',
  navHome: '홈',
  navToday: '오늘',
  navBloodPressure: '혈압',
  navBloodSugar: '혈당',
  navMedications: '약',
  navSettings: '설정',
  homeLastBp: '마지막 측정',
  homeLastBs: '마지막 혈당',
  homeNoMeasurements: '측정 기록 없음',
  homePulse: '맥박',
  homeQuickActions: '빠른 작업',
  homeQuickStats: '빠른 통계',
  homeAddBp: '혈압 측정',
  homeAddBs: '혈당 추가',
  homeManageMeds: '약 관리',
  homeMedications: '약',
  homeLowStock: '재고 부족',
  homeLowStockAlert: '재고 부족 알림',
  homePurchaseNeeded: '구매 필요',
  todayTitle: '오늘',
  todayMedSchedule: '오늘의 복약 일정',
  todayTaken: '복용함',
  todayMarkTaken: '복용 완료',
  bpTitle: '측정 기록',
  bpAdd: '혈압 추가',
  bpSystolic: '수축기 (위)',
  bpDiastolic: '이완기 (아래)',
  bpPulse: '맥박',
  bpMeasurementTime: '측정 시간',
  bpNote: '메모 (선택)',
  bpNoteHint: '예: 아침, 운동 후',
  bpNoData: '측정 기록 없음',
  bpDeleteConfirm: '이 측정 기록을 삭제하시겠습니까?',
  bpCannotUndo: '이 작업은 취소할 수 없습니다!',
  bpDeleteOld: '이전 기록 삭제',
  bpDeleteDays: '다음 일수 이전의 모든 측정 삭제:',
  bpDays: '일',
  bsTitle: '혈당 기록',
  bsAdd: '혈당 추가',
  bsGlucoseLevel: '혈당 수치',
  bsGlucoseHint: '예: 5.5',
  bsNormalRange: '정상 범위 4.0-7.0',
  bsMeasurementType: '측정 유형',
  bsFasting: '공복',
  bsBeforeMeal: '식전',
  bsAfterMeal: '식후',
  bsRandom: '무작위',
  bsNote: '메모 (선택)',
  bsNoteHint: '예: 아침, 아침 식사 전',
  bsNoData: '측정 기록 없음',
  medTitle: '약',
  medAdd: '약 추가',
  medEdit: '수정',
  medName: '약 이름',
  medNameHint: '예: 아스피린',
  medDosage: '용량',
  medDosageHint: '예: 10mg, 2 방울, 1 정',
  medTimesPerDay: '하루 횟수',
  medStock: '재고 관리',
  medCurrentStock: '현재 재고',
  medInStock: '재고',
  medLowThreshold: '재고 부족 기준',
  medAlertBelow: '이 이하일 때 알림',
  medPurchaseInterval: '구매 간격 (일)',
  medReminderWhen: '이 일수 후 구매 알림',
  medPurchaseIn: '구매까지',
  medRemaining: '남음',
  medTimeToBuy: '구매하세요!',
  medReminders: '알림',
  medEnableReminders: '알림 사용',
  medReminderTime: '시간',
  medNoData: '추가된 약 없음',
  settingsTitle: '설정',
  settingsBpReminders: '혈압 알림',
  settingsSugarReminders: '혈당 알림',
  settingsEnableBp: '혈압 알림 사용',
  settingsMeasurementsPerDay: '하루 측정 횟수',
  settingsHowMany: '하루에 몇 번 측정',
  settingsSetTimes: '알림 시간 설정',
  settingsMedAlerts: '약 알림',
  settingsLowStock: '재고 부족 알림',
  settingsPurchase: '구매 알림',
  settingsAlertsInfo: '구매 간격 종료 5 일 전 알림',
  settingsAppearance: '외관',
  settingsTheme: '테마',
  settingsThemeLight: '라이트',
  settingsThemeDark: '다크',
  settingsThemeSystem: '시스템',
  settingsBackground: '배경',
  settingsChooseBackground: '배경 선택',
  settingsAbout: '정보',
  settingsVersion: '건강 모니터 v1.0',
  settingsDescription: '혈압 모니터링 및 약 관리',
  commonAdd: '추가',
  commonSave: '저장',
  commonCancel: '취소',
  commonDelete: '삭제',
  commonEdit: '수정',
  commonAll: '전체',
};

export const TRANSLATIONS: Record<LanguageCode, Translations> = {
  en,
  ru,
  uk,
  zh,
  ko,
};

export const LANGUAGE_OPTIONS: { code: LanguageCode; label: string }[] = [
  { code: 'en', label: 'English' },
  { code: 'ru', label: 'Русский' },
  { code: 'uk', label: 'Українська' },
  { code: 'zh', label: '中文' },
  { code: 'ko', label: '한국어' },
];
