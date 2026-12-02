import { StyleSheet, Text, View } from 'react-native';
import MicButton from '@/features/voice/MicButton';
import { useVoiceRecorder } from '@/features/voice/useVoiceRecorder';
import { theme } from '@/theme';

/**
 * Consumer voice assistant (docs/VOICE_ASSISTANT.md §B).
 * TODO: upload clip to POST /ai/v1/assistant/query, play TTS reply, render grounded provider list.
 */
export default function VoiceAssistantScreen() {
  const { listening, start, stop } = useVoiceRecorder();
  return (
    <View style={styles.container}>
      <Text style={styles.example}>"Mujhe parcel ek jagah se doosri jagah bhejna hai"</Text>
      <MicButton listening={listening} onPressIn={start} onPressOut={stop} />
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, justifyContent: 'center', padding: theme.spacing(3) },
  example: { fontSize: theme.font.body, color: theme.colors.muted, textAlign: 'center', marginBottom: theme.spacing(4) },
});
