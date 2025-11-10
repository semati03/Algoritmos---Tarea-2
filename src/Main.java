
import trie.Trie;
import node.TrieNode;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        // Leer palabras desde words.txt
    List<String> words = readWordsSpaceSeparated("words.txt");
        int maxN = words.size();
        
        System.out.println("=== EXPERIMENTACIÓN TRIE ===");
        System.out.println("Total de palabras disponibles: " + maxN + " (2^18 = " + (1 << 18) + ")");
        System.out.println();

        // ========== 4.1 Consumo de Memoria para 2^i palabras ==========
        System.out.println("--- 4.1 CONSUMO DE MEMORIA (2^i palabras) ---");
        System.out.println("Midiendo consumo de memoria (nodos) para i ∈ {0, 1, 2, ..., 18}");
        System.out.println("(Guardando resultados en resultados_memoria.txt)");
        System.out.println();
        
        try (PrintWriter memoryWriter = new PrintWriter("resultados_memoria.txt")) {
            memoryWriter.println("i\t2^i\tNodos\tCaracteres");
            System.out.println("i\t2^i\tNodos\tCaracteres");
            
            for (int i = 0; i <= 18; i++) {
                int wordCount = 1 << i; // 2^i
                if (wordCount > maxN) {
                    System.out.println("Insuficientes palabras disponibles para 2^" + i);
                    break;
                }
                
                // Crear trie con las primeras 2^i palabras
                Trie trie = new Trie(Trie.Mode.FRECUENCIA);
                long totalCharacters = 0;
                
                for (int j = 0; j < wordCount; j++) {
                    trie.insert(words.get(j));
                    totalCharacters += words.get(j).length();
                }
                
                long nodeCount = trie.getNodeCount();
                memoryWriter.println(i + "\t" + wordCount + "\t" + nodeCount + "\t" + totalCharacters);
                System.out.println(i + "\t" + wordCount + "\t" + nodeCount + "\t" + totalCharacters);
            }
        }
        System.out.println();

        // ========== 4.2 Tiempo de Inserción ==========
        System.out.println("--- 4.2 TIEMPO DE INSERCIÓN (2^18 palabras) ---");
        int M = 16;
        int groupSize = (int) Math.ceil((double) maxN / M);
        System.out.println("M = " + M);
        System.out.println("Tamaño aproximado de grupo: " + groupSize);
        System.out.println("(Guardando resultados en resultados_tiempo.txt)");
        System.out.println();

        try (PrintWriter timeWriter = new PrintWriter("resultados_tiempo.txt")) {
            //nuevo trie para medir tiempos desde cero
            Trie trie = new Trie(Trie.Mode.FRECUENCIA);

            timeWriter.println("Grupo\tPalabras\tCaracteres\tTiempo (ns)\tTiempo (ms)\tTiempo normalizado (ns/car)");
            System.out.println("Grupo\tPalabras\tCaracteres\tTiempo (ms)\tTiempo norm (ns/car)");

            for (int g = 0; g < M; g++) {
                int startIdx = g * groupSize;
                int endIdx = Math.min((g + 1) * groupSize, maxN);

                if (startIdx >= maxN) break;

                //contar caracteres en este grupo
                long totalCharacters = 0;
                for (int i = startIdx; i < endIdx; i++) {
                    totalCharacters += words.get(i).length();
                }

                //tiempo de inserción del grupo
                long startTime = System.nanoTime();
                for (int i = startIdx; i < endIdx; i++) {
                    trie.insert(words.get(i));
                }
                long endTime = System.nanoTime();

                long elapsedNs = endTime - startTime;
                double elapsedMs = elapsedNs / 1_000_000.0;
                double normalizedTime = (totalCharacters > 0) ? (double) elapsedNs / totalCharacters : 0.0;

                int wordCount = endIdx - startIdx;
                timeWriter.printf("%d\t%d\t%d\t%d\t%.3f\t%.2f%n",
                        g + 1, wordCount, totalCharacters, elapsedNs, elapsedMs, normalizedTime);
                System.out.printf("%d\t%d\t%d\t%.3f\t%.2f%n",
                        g + 1, wordCount, totalCharacters, elapsedMs, normalizedTime);
            }
        }
        System.out.println();

        System.out.println("=== FIN DE EXPERIMENTACIÓN ===");
        System.out.println("Resultados guardados en:");
        System.out.println("  - resultados_memoria.txt");
        System.out.println("  - resultados_tiempo.txt");

        // ========== 4.3 Análisis de Autocompletado ==========
        System.out.println("\n--- 4.3 ANÁLISIS DE AUTOCOMPLETADO ---");
        String[] datasets = {"wikipedia.txt", "random.txt", "random_with_distribution.txt"};
        String[] datasetNames = {"wikipedia", "random", "random_dist"};
        Trie.Mode[] modes = {Trie.Mode.FRECUENCIA, Trie.Mode.RECIENTE};
        String[] modeNames = {"frecuencia", "reciente"};
        for (int d = 0; d < datasets.length; d++) {
            for (int m = 0; m < modes.length; m++) {
                String prefix = datasetNames[d] + "_" + modeNames[m];
                System.out.println("Ejecutando autocompletado: " + datasets[d] + " [" + modeNames[m] + "]");
                try {
                    autocompleteExperiment(datasets[d], modes[m], prefix);
                    System.out.println("  -> Resultados: " + prefix + "_autocomplete.txt, " + prefix + "_autocomplete_tiempo.txt");
                } catch (IOException e) {
                    System.out.println("  -> Error procesando " + datasets[d] + ": " + e.getMessage());
                }
            }
        }
        System.out.println("=== FIN DE ANÁLISIS DE AUTOCOMPLETADO ===");
    }


    // Lee archivos con palabras separadas por espacio en una sola línea
    private static List<String> readWordsSpaceSeparated(String filename) throws IOException {
        List<String> words = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    String[] tokens = line.split("\\s+");
                    for (String token : tokens) {
                        if (!token.isEmpty()) words.add(token);
                    }
                }
            }
        }
        return words;
    }

    // Estructura base para experimento 4.3 (autocompletado)
    // datasetFile: nombre del archivo, mode: Trie.Mode.FRECUENCIA o RECIENTE, outPrefix: prefijo para archivos de salida
    private static void autocompleteExperiment(String datasetFile, Trie.Mode mode, String outPrefix) throws IOException {
        List<String> words = readWordsSpaceSeparated(datasetFile);
        Trie trie = new Trie(mode);
        // Insertar todas las palabras en el trie
        for (String w : words) trie.insert(w);

        // Leer el texto de referencia (palabras separadas por espacio)
        List<String> textWords = readWordsSpaceSeparated(datasetFile);
        int L = textWords.size();
        long totalChars = 0;
        for (String w : textWords) totalChars += w.length();

        // Resultados: para cada 2^i palabras
        int maxPow = 21;
        int[] checkpoints = new int[maxPow + 2];
        for (int i = 0; i <= maxPow; i++) checkpoints[i] = 1 << i;
        checkpoints[maxPow + 1] = L;

        long charsTyped = 0;
        long charsTypedAtCheckpoint = 0;
        int checkpointIdx = 0;

        long startTime = System.nanoTime();
        try (PrintWriter writer = new PrintWriter(outPrefix + "_autocomplete.txt")) {
            writer.println("i\tpalabras\tcaracteres_escritos\tporcentaje\ttotal_caracteres");
            for (int wordIdx = 0; wordIdx < L; wordIdx++) {
                String w = textWords.get(wordIdx);
                TrieNode v = trie.getRoot();
                int typed = 0;
                boolean found = true;
                for (int c = 0; c < w.length(); c++) {
                    v = trie.descend(v, w.charAt(c));
                    typed++;
                    if (v == null) {
                        found = false;
                        break;
                    }
                    TrieNode auto = trie.autocomplete(v);
                    if (auto != null && auto.isTerminal() && w.equals(auto.getStr())) {
                        break;
                    }
                }
                if (!found) typed = w.length();
                charsTyped += typed;
                // Solo actualizar prioridad si la palabra existe en el trie
                if (found && v != null) trie.updatePriority(v);

                // Checkpoint: guardar resultado en cada 2^i y al final
                if (checkpointIdx < checkpoints.length && wordIdx + 1 == checkpoints[checkpointIdx]) {
                    double pct = (totalChars > 0) ? (100.0 * charsTyped / totalChars) : 0.0;
                    writer.printf("%d\t%d\t%d\t%.4f\t%d\n", checkpointIdx, wordIdx + 1, charsTyped, pct, totalChars);
                    checkpointIdx++;
                }
            }
        }
        long endTime = System.nanoTime();
        double elapsedMs = (endTime - startTime) / 1_000_000.0;
        try (PrintWriter tWriter = new PrintWriter(outPrefix + "_autocomplete_tiempo.txt")) {
            tWriter.printf("Tiempo total (ms): %.3f\n", elapsedMs);
            tWriter.printf("Palabras: %d\n", L);
            tWriter.printf("Caracteres: %d\n", totalChars);
            tWriter.printf("Tiempo por palabra (us): %.3f\n", 1000.0 * elapsedMs / L);
            tWriter.printf("Tiempo por caracter (us): %.3f\n", 1000.0 * elapsedMs / totalChars);
        }
    }
}
