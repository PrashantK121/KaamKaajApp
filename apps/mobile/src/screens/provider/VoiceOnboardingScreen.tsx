import { useState } from 'react';
import { StyleSheet, Text, View } from 'react-native';
import type { NativeStackScreenProps } from '@react-navigation/native-stack';
import { useTranslation } from 'react-i18next';
import BigButton from '@/components/BigButton';
import MicButton from '@/features/voice/MicButton';
import { useVoiceRecorder } from '@/features/voice/useVoiceRecorder';
import type { RootStackParamList } from '@/navigation/RootNavigator';
import { theme } from '@/theme';

type Props = NativeStackScreenProps<RootStackParamList, 'VoiceOnboarding'>;

/**
 * Step-by-step voice registration with confirm/repeat loop (docs/VOICE_ASSISTANT.md §A).
 * TODO: POST /ai/v1/onboarding/sessions, play question audio, upload answers, show parsed value.
 */
export default function VoiceOnboardingScreen({ navigation }: Props) {
  const { t } = useTranslation();
  const { listening, start, stop } = useVoiceRecorder();
  const [prompt] = useState('Aapka naam kya hai?');
  const [understood] = useState<string | null>(null);

  return (
    <View style={styles.container}>
      <Text style={styles.prompt}>{prompt}</Text>
      <MicButton listening={listening} onPressIn={start} onPressOut={stop} />
      {understood && (
        <>
          <Text style={styles.understood}>Aapne kaha: {understood}</Text>
          <BigButton label={t('onboarding.confirmYes')} color={theme.colors.success} onPress={() => undefined} />
          <BigButton label={t('onboarding.confirmNo')} onPress={() => undefined} />
        </>
      )}
      <BigButton label={t('onboarding.manual')} color={theme.colors.muted} onPress={() => navigation.navigate('ProviderDashboard')} />
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, justifyContent: 'center', padding: theme.spacing(3) },
  prompt: { fontSize: theme.font.title, textAlign: 'center', marginBottom: theme.spacing(4) },
  understood: { fontSize: theme.font.body, textAlign: 'center', marginVertical: theme.spacing(2) },
});
