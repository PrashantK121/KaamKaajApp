import { StyleSheet, Text, View } from 'react-native';
import type { NativeStackScreenProps } from '@react-navigation/native-stack';
import { useTranslation } from 'react-i18next';
import BigButton from '@/components/BigButton';
import type { RootStackParamList } from '@/navigation/RootNavigator';
import { theme } from '@/theme';

type Props = NativeStackScreenProps<RootStackParamList, 'RoleSelect'>;

// TODO: play audio prompt of the question for low-literacy users.
export default function RoleSelectScreen({ navigation }: Props) {
  const { t } = useTranslation();
  return (
    <View style={styles.container}>
      <Text style={styles.title}>KaamKaaj</Text>
      <Text style={styles.q}>{t('role.question')}</Text>
      <BigButton icon="🔎" label={t('role.consumer')} onPress={() => navigation.navigate('Login', { role: 'consumer' })} />
      <BigButton icon="🛠️" label={t('role.provider')} onPress={() => navigation.navigate('Login', { role: 'provider' })} />
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, justifyContent: 'center', padding: theme.spacing(3), backgroundColor: theme.colors.background },
  title: { fontSize: theme.font.huge, fontWeight: '800', textAlign: 'center', color: theme.colors.primary },
  q: { fontSize: theme.font.title, textAlign: 'center', marginVertical: theme.spacing(3) },
});
