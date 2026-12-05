import { Alert, Platform } from 'react-native';

// Alert.alert không chạy trên web
export const notify = (message) =>
  Platform.OS === 'web' ? window.alert(message) : Alert.alert(message);
