import { useState } from 'react';

/**
 * TODO(feature/voice-recording): implement with expo-audio
 *  - request mic permission + record consent (docs/COMPLIANCE.md)
 *  - record ≤15s m4a/opus clip
 *  - return local file URI for multipart upload to ai-service
 */
export function useVoiceRecorder() {
  const [listening, setListening] = useState(false);
  const [lastClipUri, setLastClipUri] = useState<string | null>(null);

  const start = async () => setListening(true);
  const stop = async () => {
    setListening(false);
    setLastClipUri(null); // placeholder until recording is implemented
    return lastClipUri;
  };

  return { listening, start, stop, lastClipUri };
}
