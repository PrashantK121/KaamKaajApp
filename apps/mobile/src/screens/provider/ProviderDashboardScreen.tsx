import { useState } from 'react';
import { StyleSheet, Switch, Text, View } from 'react-native';
import type { NativeStackScreenProps } from '@react-navigation/native-stack';
import { useTranslation } from 'react-i18next';
import BigButton from '@/components/BigButton';
import { coreApi } from '@/api/client';
import type { RootStackParamList } from '@/navigation/RootNavigator';
import { theme } from '@/theme';

type Props = NativeStackScreenProps<RootStackParamList, 'ProviderDashboard'>;

/** "Main abhi available hoon" toggle — auto-expires server-side (kaamkaaj.availability.*). */
export default function ProviderDashboardScreen({ navigation }: Props) {
  const { t } = useTranslation();
  const [available, setAvailable] = useState(false);

  const toggle = async (value: boolean) => {
    setAvailable(value);
    await coreApi('/v1/providers/me/availability', { method: 'PUT', body: JSON.stringify({ available: value }) }).catch(
      () => setAvailable(!value),
    );
  };

  return (
    <View style={styles.container}>
      <View style={styles.row}>
        <Text style={styles.label}>{t('provider.availableToggle')}</Text>
        <Switch value={available} onValueChange={toggle} />
      </View>
      <Text style={styles.label}>{t('provider.businessHours')}: —</Text>
      <Text style={styles.label}>{t('provider.rateCard')}: —</Text>
      <BigButton label={t('subscription.title')} onPress={() => navigation.navigate('Subscription')} />
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, padding: theme.spacing(3) },
  row: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center', marginBottom: theme.spacing(2) },
  label: { fontSize: theme.font.body, marginBottom: theme.spacing(1) },
});
