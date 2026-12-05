import { useCallback, useState } from 'react';
import { ScrollView, StyleSheet, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { useFocusEffect } from '@react-navigation/native';
import Button from '../components/Button';
import ErrorView from '../components/ErrorView';
import { getOrder } from '../services/api';
import { useServerEvent } from '../services/socket';
import { formatMoney, formatTime } from '../utils/format';

export default function TableDetailScreen({ navigation, route }) {
  const { orderId } = route.params;
  const [order, setOrder] = useState(null);
  const [error, setError] = useState('');

  const load = useCallback(async () => {
    try {
      const data = await getOrder(orderId);
      setOrder(data);
      setError('');
      navigation.setOptions({ title: data.table.name });
    } catch (e) {
      setError(e.message);
    }
  }, [orderId, navigation]);

  useFocusEffect(
    useCallback(() => {
      load();
    }, [load])
  );

  useServerEvent(({ type, data }) => {
    if (type === 'RECONNECTED') load();
    else if (type === 'ORDER_ITEMS_ADDED' && data.id === orderId) setOrder(data);
  });

  if (error) return <ErrorView message={error} onRetry={load} />;
  if (!order) return <Text style={styles.content}>Đang tải…</Text>;

  const addMore = () =>
    navigation.navigate('Menu', {
      tableId: order.table.id,
      tableName: order.table.name,
      orderId: order.id,
    });

  return (
    <SafeAreaView style={styles.screen} edges={['bottom']}>
      <ScrollView contentContainerStyle={styles.content}>
        <Text style={styles.code}>{order.orderCode}</Text>
        <Text>
          Nhân viên: {order.waiterName} · Giờ vào: {formatTime(order.createdAt)}
        </Text>
        {order.items.map((item) => (
          <View key={item.id} style={styles.row}>
            <View style={styles.info}>
              <Text>
                {item.itemName} × {item.quantity}
              </Text>
              {item.note ? <Text style={styles.note}>{item.note}</Text> : null}
            </View>
            <Text>{formatMoney(item.lineTotal)}</Text>
          </View>
        ))}
        <Text style={styles.total}>Tổng: {formatMoney(order.total)}</Text>
      </ScrollView>
      <View style={styles.footer}>
        {order.status === 'OPEN' ? <Button title="Thêm món" onPress={addMore} /> : <Text>Đã thanh toán</Text>}
      </View>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1 },
  content: { padding: 16, gap: 8 },
  code: { fontSize: 20, fontWeight: 'bold' },
  row: { flexDirection: 'row', backgroundColor: '#fff', padding: 12, borderRadius: 8, gap: 8 },
  info: { flex: 1 },
  note: { color: '#6B7280', fontStyle: 'italic' },
  total: { fontSize: 18, fontWeight: 'bold', textAlign: 'right' },
  footer: { padding: 12 },
});
