import React, { useState } from "react";
import { Button, SafeAreaView, Text, View } from "react-native";
import { getBimwarpJsi } from "../../bindings/react-native";

export function BimViewerScreen({ modelPath }: { modelPath: string }) {
  const [summary, setSummary] = useState("Tap Load to stream meshes via Zero-Copy JSI");

  const handleLoad = () => {
    const jsi = getBimwarpJsi();
    let meshes = 0;
    let vertices = 0;

    const rc = jsi.streamMeshesZeroCopy(modelPath, (mesh) => {
      meshes += 1;
      vertices += mesh.vertexCount;
      // Direct ArrayBuffer view over Rust-aligned Float32 memory (zero JSON bridge copy)
      const positions = new Float32Array(mesh.positionsBuffer);
      if (positions.length > 0 && meshes === 1) {
        // Upload directly to WebGL / Metal / Filament / Three.js BufferGeometry
      }
      return true;
    });

    setSummary(
      rc === 0
        ? `Loaded ${meshes} meshes (${vertices.toLocaleString()} vertices) via JSI`
        : `Bimwarp JSI error code: ${rc}`,
    );
  };

  return (
    <SafeAreaView style={{ flex: 1, justifyContent: "center", padding: 24 }}>
      <View style={{ gap: 16 }}>
        <Text style={{ fontSize: 18, fontWeight: "700" }}>Bimwarp React Native JSI Sample</Text>
        <Text>{summary}</Text>
        <Button title="Load Model (Zero-Copy JSI)" onPress={handleLoad} />
      </View>
    </SafeAreaView>
  );
}
