// Màn tạm của APP-01 để kiểm tra lớp API; APP-02 sẽ thay bằng điều hướng
import { useEffect, useState } from 'react';
import { ScrollView, StyleSheet, Text } from 'react-native';
import { StatusBar } from 'expo-status-bar';
import { USE_MOCK } from './src/config';
import { getTables } from './src/services/api';
import { COLORS, TABLE_STATUS, formatMoney } from './src/utils/format';

export default function App() {
  const [tables, setTables] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    getTables().then(setTables).catch((e) => setError(e.message));
  }, []);

  return (
    <ScrollView style={styles.screen} contentContainerStyle={styles.content}>
      <Text style={styles.title}>Kiểm tra API ({USE_MOCK ? 'mock' : 'server'})</Text>
      {error ? <Text>{error}</Text> : null}
      {tables.map((t) => (
        <Text key={t.id} style={{ color: TABLE_STATUS[t.status].color }}>
          {t.name}: {TABLE_STATUS[t.status].label}
          {t.currentOrder ? ` – ${formatMoney(t.currentOrder.total)}` : ''}
        </Text>
      ))}
      <StatusBar style="dark" />
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1, backgroundColor: COLORS.background },
  content: { padding: 24, paddingTop: 64, gap: 8 },
  title: { fontSize: 18, fontWeight: 'bold', color: COLORS.primary },
});
