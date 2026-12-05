import { useCallback, useState } from 'react';
import { Pressable, RefreshControl, ScrollView, StyleSheet, Text, View } from 'react-native';
import { useFocusEffect } from '@react-navigation/native';
import ErrorView from '../components/ErrorView';
import { getTables } from '../services/api';
import { isMock } from '../services/server';
import { useServerEvent } from '../services/socket';
import { TABLE_STATUS, formatMoney } from '../utils/format';
import { loadWaiter } from '../utils/waiter';

export default function TableMapScreen({ navigation }) {
  const [tables, setTables] = useState([]);
  const [waiter, setWaiter] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const load = useCallback(async () => {
    setLoading(true);
    try {
      setTables(await getTables());
      setError('');
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }, []);

  useFocusEffect(
    useCallback(() => {
      load();
      loadWaiter().then((name) => setWaiter(name || ''));
    }, [load])
  );

  // Có thay đổi hoặc vừa kết nối lại thì tải lại từ server
  useServerEvent(load);

  const open = (table) =>
    table.currentOrder
      ? navigation.navigate('TableDetail', { orderId: table.currentOrder.id })
      : navigation.navigate('Menu', { tableId: table.id, tableName: table.name });

  const areas = [...new Set(tables.map((t) => t.area))];

  return (
    <ScrollView
      contentContainerStyle={styles.content}
      refreshControl={<RefreshControl refreshing={loading} onRefresh={load} />}
    >
      <View style={styles.header}>
        <Text>Nhân viên: {waiter}</Text>
        <Pressable onPress={() => navigation.navigate('SelectWaiter')}>
          <Text style={styles.link}>Đổi nhân viên</Text>
        </Pressable>
      </View>
      <Pressable onPress={() => navigation.navigate('Server')}>
        <Text style={styles.link}>{isMock() ? 'Đang dùng dữ liệu mẫu' : 'Server'} ⚙</Text>
      </Pressable>
      {error ? <ErrorView message={error} onRetry={load} /> : null}
      {areas.map((area) => (
        <View key={area}>
          <Text style={styles.area}>{area}</Text>
          <View style={styles.grid}>
            {tables
              .filter((t) => t.area === area)
              .map((t) => (
                <Pressable
                  key={t.id}
                  style={[styles.card, { backgroundColor: TABLE_STATUS[t.status].color }]}
                  onPress={() => open(t)}
                >
                  <Text style={styles.name}>{t.name}</Text>
                  {t.currentOrder ? (
                    <>
                      <Text style={styles.info}>{t.currentOrder.itemCount} món</Text>
                      <Text style={styles.info}>{formatMoney(t.currentOrder.total)}</Text>
                    </>
                  ) : (
                    <Text style={styles.info}>Trống · {t.capacity} chỗ</Text>
                  )}
                </Pressable>
              ))}
          </View>
        </View>
      ))}
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  content: { padding: 12, paddingBottom: 48 },
  header: { flexDirection: 'row', justifyContent: 'space-between' },
  link: { color: '#C2410C', fontWeight: 'bold' },
  area: { fontSize: 17, fontWeight: 'bold', marginTop: 16, marginBottom: 8 },
  grid: { flexDirection: 'row', flexWrap: 'wrap', justifyContent: 'space-between', rowGap: 10 },
  card: { width: '48%', minHeight: 96, borderRadius: 10, padding: 12, justifyContent: 'center' },
  name: { color: '#fff', fontSize: 18, fontWeight: 'bold' },
  info: { color: '#fff' },
});
