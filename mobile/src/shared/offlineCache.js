// ذاكرة التخزين الأوفلاين للتحليلات المحفوظة — مدرسة الشطرنج
import AsyncStorage from '@react-native-async-storage/async-storage';

const KEY = '@chess_school_offline_analyses_v1';

export async function getOfflineAnalyses() {
  const raw = await AsyncStorage.getItem(KEY);
  return raw ? JSON.parse(raw) : [];
}

export async function saveOfflineAnalysis(entry) {
  const existing = await getOfflineAnalyses();
  const next = [{ ...entry, savedAt: new Date().toISOString() }, ...existing].slice(0, 40);
  await AsyncStorage.setItem(KEY, JSON.stringify(next));
  return next;
}
