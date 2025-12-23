import java.nio.file.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;

public class Main {

    // Синхронное копирование файла
    public static void copyFileSynchronously(String sourcePath, String destinationPath) throws Exception {
        Path source = Paths.get(sourcePath);
        Path destination = Paths.get(destinationPath);

        // Создаем папки для файла, если их нет
        Files.createDirectories(destination.getParent());

        // Копируем файл
        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Файл скопирован: " + sourcePath + " → " + destinationPath);
    }

    // Асинхронное копирование файла
    public static CompletableFuture<Void> copyFileAsynchronously(String sourcePath, String destinationPath) {
        return CompletableFuture.runAsync(() -> {
            try {
                copyFileSynchronously(sourcePath, destinationPath);
            } catch (Exception e) {
                throw new RuntimeException("Ошибка при копировании: " + sourcePath, e);
            }
        }, Executors.newSingleThreadExecutor());
    }

    public static void main(String[] args) throws Exception {
        // Создаем тестовый файл
        String testContent = "Это тестовый файл для проверки копирования!";
        Files.writeString(Paths.get("test.txt"), testContent);
        System.out.println("Создан тестовый файл: test.txt");

        System.out.println("\n=== ПРОВЕРКА СИНХРОННОГО КОПИРОВАНИЯ ===");
        long startTime = System.currentTimeMillis();

        copyFileSynchronously("test.txt", "backup/sync_copy.txt");

        long syncTime = System.currentTimeMillis() - startTime;
        System.out.println("Синхронное копирование выполнено за: " + syncTime + " мс");

        System.out.println("\n=== ПРОВЕРКА АСИНХРОННОГО КОПИРОВАНИЯ ===");
        startTime = System.currentTimeMillis();

        // Запускаем несколько асинхронных копий одновременно
        CompletableFuture<Void> firstCopy = copyFileAsynchronously("test.txt", "backup/async_copy1.txt");
        CompletableFuture<Void> secondCopy = copyFileAsynchronously("test.txt", "backup/async_copy2.txt");
        CompletableFuture<Void> thirdCopy = copyFileAsynchronously("test.txt", "backup/async_copy3.txt");

        // Ждем завершения всех копий
        CompletableFuture.allOf(firstCopy, secondCopy, thirdCopy).join();

        long asyncTime = System.currentTimeMillis() - startTime;
        System.out.println("Все асинхронные копии выполнены за: " + asyncTime + " мс");

        System.out.println("\n=== РЕЗУЛЬТАТЫ ===");
        System.out.println("Время синхронного копирования: " + syncTime + " мс");
        System.out.println("Время асинхронного копирования (3 файла): " + asyncTime + " мс");
    }
}