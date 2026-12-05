import { useEffect, useState } from 'react';
import { StatusBar } from 'expo-status-bar';
import { DefaultTheme, NavigationContainer } from '@react-navigation/native';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import { SafeAreaProvider } from 'react-native-safe-area-context';
import MenuScreen from './src/screens/MenuScreen';
import SelectWaiterScreen from './src/screens/SelectWaiterScreen';
import TableDetailScreen from './src/screens/TableDetailScreen';
import TableMapScreen from './src/screens/TableMapScreen';
import { COLORS } from './src/utils/format';
import { loadWaiter } from './src/utils/waiter';

const Stack = createNativeStackNavigator();
const theme = {
  ...DefaultTheme,
  colors: { ...DefaultTheme.colors, primary: COLORS.primary, background: COLORS.background },
};

export default function App() {
  const [initialRoute, setInitialRoute] = useState(null);

  // Đã chọn nhân viên từ trước thì vào thẳng sơ đồ bàn
  useEffect(() => {
    loadWaiter()
      .then((name) => setInitialRoute(name ? 'TableMap' : 'SelectWaiter'))
      .catch(() => setInitialRoute('SelectWaiter'));
  }, []);

  if (!initialRoute) return null;

  return (
    <SafeAreaProvider>
      <NavigationContainer theme={theme}>
        <Stack.Navigator initialRouteName={initialRoute}>
          <Stack.Screen name="SelectWaiter" component={SelectWaiterScreen} options={{ title: 'Chọn nhân viên' }} />
          <Stack.Screen name="TableMap" component={TableMapScreen} options={{ title: 'Sơ đồ bàn' }} />
          <Stack.Screen
            name="Menu"
            component={MenuScreen}
            options={({ route }) => ({ title: `Chọn món – ${route.params.tableName}` })}
          />
          <Stack.Screen name="TableDetail" component={TableDetailScreen} options={{ title: 'Chi tiết bàn' }} />
        </Stack.Navigator>
      </NavigationContainer>
      <StatusBar style="dark" />
    </SafeAreaProvider>
  );
}
