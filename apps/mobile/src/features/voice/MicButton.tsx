import { Pressable, StyleSheet, Text } from 'react-native';
import { useTranslation } from 'react-i18next';
import { theme } from '@/theme';

type Props = { listening: boolean; onPressIn: () => void; onPressOut: () => void };

/** Press-and-hold to talk. Recording is wired in useVoiceRecorder (TODO: expo-audio). */
export default function MicButton({ listening, onPressIn, onPressOut }: Props) {
  const { t } = useTranslation();
  return (
    <Pressable
      accessibilityRole="button"
      accessibilityLabel={t('voice.tapToSpeak')}
      onPressIn={onPressIn}
      onPressOut={onPressOut}
      style={[styles.mic, listening && styles.active]}
    >
      <Text style={styles.icon}>🎙️</Text>
      <Text style={styles.label}>{listening ? t('voice.listening') : t('voice.tapToSpeak')}</Text>
    </Pressable>
  );
}

const styles = StyleSheet.create({
  mic: {
    alignSelf: 'center',
    width: 160,
    height: 160,
    borderRadius: 80,
    backgroundColor: theme.colors.primary,
    justifyContent: 'center',
    alignItems: 'center',
  },
  active: { backgroundColor: theme.colors.success },
  icon: { fontSize: 48 },
  label: { color: theme.colors.primaryText, fontSize: 14, marginTop: 4 },
});
