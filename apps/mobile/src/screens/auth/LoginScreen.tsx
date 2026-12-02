import { useState } from 'react';
import { ActivityIndicator, StyleSheet, Text, View } from 'react-native';
import type { NativeStackScreenProps } from '@react-navigation/native-stack';
import { useTranslation } from 'react-i18next';
import BigButton from '@/components/BigButton';
import { loginWithWhatsApp } from '@/features/auth/whatsappLogin';
import type { RootStackParamList } from '@/navigation/RootNavigator';
import { theme } from '@/theme';

type Props = NativeStackScreenProps<RootStackParamList, 'Login'>;

export default function LoginScreen({ navigation, route }: Props) {
  const { t } = useTranslation();
  const [waiting, setWaiting] = useState(false);
  const { role } = route.params;

  const onLogin = async () => {
    setWaiting(true);
    try {
      const ok = await loginWithWhatsApp(role);
      if (ok) navigation.replace(role === 'provider' ? 'VoiceOnboarding' : 'ConsumerHome');
    } finally {
      setWaiting(false);
    }
  };

  return (
    <View style={styles.container}>
      {waiting ? (
        <>
          <ActivityIndicator size="large" color={theme.colors.primary} />
          <Text style={styles.hint}>{t('auth.waiting')}</Text>
        </>
      ) : (
        <BigButton icon="💬" color={theme.colors.whatsapp} label={t('auth.whatsappLogin')} onPress={onLogin} />
      )}
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, justifyContent: 'center', padding: theme.spacing(3) },
  hint: { fontSize: theme.font.body, textAlign: 'center', marginTop: theme.spacing(2) },
});
