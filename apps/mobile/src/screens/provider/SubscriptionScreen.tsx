import { StyleSheet, Text, View } from 'react-native';
import { useTranslation } from 'react-i18next';
import { theme } from '@/theme';

/** TODO: GET /v1/plans + /v1/subscriptions/me; Razorpay checkout (UPI AutoPay). See docs/SUBSCRIPTIONS.md. */
export default function SubscriptionScreen() {
  const { t } = useTranslation();
  return (
    <View style={styles.container}>
      <Text style={styles.title}>{t('subscription.trial')}</Text>
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, padding: theme.spacing(3) },
  title: { fontSize: theme.font.title, fontWeight: '700' },
});
