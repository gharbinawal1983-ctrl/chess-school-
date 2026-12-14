// تطبيق الجوال المرافق (React Native + Expo) — مدرسة الشطرنج
// يغلف نسخة الويب/PWA مع إشعارات الجوال والمشاركة والحفظ دون اتصال وتوليد Chess960

import React, { useEffect, useState } from 'react';
import { SafeAreaView, StyleSheet, Text, TouchableOpacity, View, ScrollView, Share, Alert } from 'react-native';
import { WebView } from 'react-native-webview';
import * as Notifications from 'expo-notifications';
import { useTranslation } from 'react-i18next';
import { setMobileLanguage } from './src/i18n';
import { generateChess960Fen } from './src/shared/variants';
import { getOfflineAnalyses, saveOfflineAnalysis } from './src/shared/offlineCache';

const PWA_URL = process.env.EXPO_PUBLIC_PWA_URL || 'http://10.0.2.2:4173';

export default function App() {
  const { t, i18n } = useTranslation();
  const [tab, setTab] = useState('web');
  const [offlineItems, setOfflineItems] = useState([]);
  const [pos960, setPos960] = useState(() => generateChess960Fen(518));

  useEffect(() => {
    getOfflineAnalyses().then(setOfflineItems).catch(() => {});
  }, []);

  async function scheduleStudyReminder() {
    const perms = await Notifications.requestPermissionsAsync();
    if (!perms.granted) {
      Alert.alert(t('title'), 'يرجى السماح بالإشعارات لتفعيل التذكير.');
      return;
    }
    await Notifications.scheduleNotificationAsync({
      content: {
        title: t('title'),
        body: 'حان وقت مراجعة ألغاز الريبيرتوار والتقرير الأسبوعي!'
      },
      trigger: { seconds: 60 }
    });
    Alert.alert(t('title'), 'تمت جدولة إشعار التذكير بعد دقيقة واحدة.');
  }

  async function shareAnalysis() {
    await Share.share({
      message: `${t('title')} — Chess960 #${pos960.id}\nFEN: ${pos960.fen}`
    });
  }

  async function pinCurrentOffline() {
    const updated = await saveOfflineAnalysis({
      title: `Chess960 #${pos960.id}`,
      fen: pos960.fen
    });
    setOfflineItems(updated);
    setTab('offline');
  }

  return (
    <SafeAreaView style={styles.root}>
      <View style={styles.header}>
        <View>
          <Text style={styles.headerTitle}>{t('title')}</Text>
          <Text style={styles.headerSub}>{t('subtitle')}</Text>
        </View>
        <View style={styles.langRow}>
          {['ar', 'en', 'fr'].map((code) => (
            <TouchableOpacity
              key={code}
              style={[styles.chip, i18n.language === code && styles.chipActive]}
              onPress={() => setMobileLanguage(code)}
            >
              <Text style={styles.chipText}>{code.toUpperCase()}</Text>
            </TouchableOpacity>
          ))}
        </View>
      </View>

      <View style={styles.tabs}>
        {[
          ['web', t('tabWeb')],
          ['variants', t('tabVariants')],
          ['offline', t('tabOffline')]
        ].map(([id, label]) => (
          <TouchableOpacity
            key={id}
            style={[styles.tabBtn, tab === id && styles.tabActive]}
            onPress={() => setTab(id)}
          >
            <Text style={styles.tabText}>{label}</Text>
          </TouchableOpacity>
        ))}
      </View>

      {tab === 'web' && (
        <View style={{ flex: 1 }}>
          <WebView source={{ uri: PWA_URL }} style={{ flex: 1 }} />
          <View style={styles.toolbar}>
            <TouchableOpacity style={styles.btn} onPress={scheduleStudyReminder}>
              <Text style={styles.btnText}>{t('notifyBtn')}</Text>
            </TouchableOpacity>
            <TouchableOpacity style={styles.btn} onPress={shareAnalysis}>
              <Text style={styles.btnText}>{t('shareBtn')}</Text>
            </TouchableOpacity>
          </View>
        </View>
      )}

      {tab === 'variants' && (
        <ScrollView contentContainerStyle={styles.panel}>
          <Text style={styles.cardTitle}>Chess960 #{pos960.id}</Text>
          <Text style={styles.mono}>{pos960.fen}</Text>
          <TouchableOpacity style={styles.primaryBtn} onPress={() => setPos960(generateChess960Fen())}>
            <Text style={styles.primaryBtnText}>{t('generate960')}</Text>
          </TouchableOpacity>
          <TouchableOpacity style={styles.btn} onPress={pinCurrentOffline}>
            <Text style={styles.btnText}>{t('saveOfflineBtn')}</Text>
          </TouchableOpacity>
        </ScrollView>
      )}

      {tab === 'offline' && (
        <ScrollView contentContainerStyle={styles.panel}>
          {offlineItems.map((item, idx) => (
            <View key={idx} style={styles.card}>
              <Text style={styles.cardTitle}>{item.title}</Text>
              <Text style={styles.mono}>{item.fen}</Text>
            </View>
          ))}
        </ScrollView>
      )}
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  root: { flex: 1, backgroundColor: '#f6f4ee' },
  header: { backgroundColor: '#2d6a4f', padding: 14, flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  headerTitle: { color: '#fff', fontSize: 18, fontWeight: 'bold' },
  headerSub: { color: '#d8f3dc', fontSize: 12 },
  langRow: { flexDirection: 'row', gap: 6 },
  chip: { paddingHorizontal: 8, paddingVertical: 4, borderRadius: 8, backgroundColor: 'rgba(255,255,255,0.2)' },
  chipActive: { backgroundColor: '#1b4332' },
  chipText: { color: '#fff', fontWeight: 'bold', fontSize: 12 },
  tabs: { flexDirection: 'row', backgroundColor: '#fff', borderBottomWidth: 1, borderColor: '#dce3de' },
  tabBtn: { flex: 1, padding: 10, alignItems: 'center' },
  tabActive: { borderBottomWidth: 3, borderColor: '#2d6a4f' },
  tabText: { fontSize: 12, fontWeight: '600', color: '#1d2420' },
  toolbar: { flexDirection: 'row', gap: 8, padding: 10, backgroundColor: '#fff' },
  panel: { padding: 16, gap: 12 },
  card: { backgroundColor: '#fff', padding: 12, borderRadius: 10 },
  cardTitle: { fontSize: 16, fontWeight: 'bold', marginBottom: 6 },
  mono: { fontSize: 12, color: '#333' },
  primaryBtn: { backgroundColor: '#2d6a4f', padding: 12, borderRadius: 10, alignItems: 'center' },
  primaryBtnText: { color: '#fff', fontWeight: 'bold' },
  btn: { flex: 1, backgroundColor: '#e7f3ec', padding: 10, borderRadius: 10, alignItems: 'center' },
  btnText: { color: '#1b4332', fontWeight: 'bold', fontSize: 12 }
});
