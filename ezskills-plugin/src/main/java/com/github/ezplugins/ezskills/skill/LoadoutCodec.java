package com.github.ezplugins.ezskills.skill;

import com.github.ezplugins.ezskills.ability.AbilityLoadouts;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;

/** Encodes saved combinations into a single storage column. */
final class LoadoutCodec {

    private LoadoutCodec() {
    }

    static String encode(AbilityLoadouts loadouts) {
        try {
            final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (DataOutputStream out = new DataOutputStream(bytes)) {
                final String selected = loadouts.getSelected();
                out.writeUTF(selected == null ? "" : selected);
                final var entries = loadouts.getAll();
                out.writeInt(entries.size());
                for (var entry : entries.entrySet()) {
                    out.writeUTF(entry.getKey());
                    out.writeInt(entry.getValue().size());
                    for (String ability : entry.getValue()) {
                        out.writeUTF(ability);
                    }
                }
            }
            return Base64.getEncoder().encodeToString(bytes.toByteArray());
        }
        catch (IOException e) {
            throw new IllegalStateException("Could not encode ability loadouts", e);
        }
    }

    static void decode(String encoded, AbilityLoadouts target) {
        if (encoded == null || encoded.isEmpty()) {
            return;
        }
        try (DataInputStream in = new DataInputStream(
                new ByteArrayInputStream(Base64.getDecoder().decode(encoded)))) {
            final String selected = in.readUTF();
            final int count = in.readInt();
            if (count < 0 || count > 1000) {
                return;
            }
            final var restored = new AbilityLoadouts();
            for (int i = 0; i < count; i++) {
                final String name = in.readUTF();
                final int size = in.readInt();
                if (size < 0 || size > 1000) {
                    return;
                }
                final var abilities = new ArrayList<String>();
                for (int j = 0; j < size; j++) {
                    abilities.add(in.readUTF());
                }
                restored.put(name, abilities);
            }
            restored.getAll().forEach(target::put);
            if (!selected.isEmpty()) {
                target.select(selected);
            }
        }
        catch (IOException | IllegalArgumentException ignored) {
            // Ignore invalid stored loadout data.
        }
    }
}
