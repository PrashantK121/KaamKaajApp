import { Linking, StyleSheet, Text, View } from 'react-native';
import type { NativeStackScreenProps } from '@react-navigation/native-stack';
import { useTranslation } from 'react-i18next';
import BigButton from '@/components/BigButton';
import { coreApi } from '@/api/client';
import type { RootStackParamList } from '@/navigation/RootNavigator';
import { theme } from '@/theme';

type Props = NativeStackScreenProps<RootStackParamList, 'ProviderDetail'>;

/**
 * Directory model: no booking. Consumer contacts the provider directly.
 * Each tap logs a contact event (gates ratings — docs/PRD.md §5.5).
 */
export default function ProviderDetailScreen({ route }: Props) {
  const { t } = useTranslation();
  const { providerId } = route.params;
  const phone = '+910000000000'; // TODO: load GET /v1/providers/{id}

  const contact = async (channel: 'CALL' | 'WHATSAPP') => {
    coreApi(`/v1/providers/${providerId}/contact-events`, { method: 'POST', body: JSON.stringify({ channel }) }).catch(
      () => undefined,
    );
    await Linking.openURL(channel === 'CALL' ? `tel:${phone}` : `https://wa.me/${phone.replace('+', '')}`);
  };

  return (
    <View style={styles.container}>
      <Text style={styles.name}>Provider {providerId}</Text>
      <Text style={styles.section}>{t('provider.rateCard')}: —</Text>
      <Text style={styles.section}>{t('provider.businessHours')}: —</Text>
      <BigButton icon="📞" label={t('provider.call')} onPress={() => contact('CALL')} />
      <BigButton icon="💬" color={theme.colors.whatsapp} label={t('provider.whatsapp')} onPress={() => contact('WHATSAPP')} />
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, padding: theme.spacing(3) },
  name: { fontSize: theme.font.title, fontWeight: '800', marginBottom: theme.spacing(2) },
  section: { fontSize: theme.font.body, marginBottom: theme.spacing(1) },
});
