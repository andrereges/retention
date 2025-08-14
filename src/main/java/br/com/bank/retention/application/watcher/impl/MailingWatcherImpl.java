package br.com.bank.retention.application.watcher.impl;

import br.com.bank.retention.application.watcher.MailingWatcher;
import br.com.bank.retention.domain.usecase.SaveMailingDatabaseUseCase;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class MailingWatcherImpl implements MailingWatcher {

    private static final String DIRECTORY = "C:\\Users\\Lenovo\\Documents\\retention";
    private final SaveMailingDatabaseUseCase saveMailingDatabaseUseCase;

    @PostConstruct
    public void startWatching() {
        Thread thread = new Thread(this::watch);
        thread.setDaemon(true);
        thread.start();
    }

    private void watch() {
        try(WatchService watchService = Paths.get(DIRECTORY).getFileSystem().newWatchService()) {
            Paths.get(DIRECTORY).register(watchService, StandardWatchEventKinds.ENTRY_CREATE);

            log.info("Monitorando diretorio: {}", DIRECTORY);

            while (true) {
                WatchKey key = watchService.take();

                for (WatchEvent<?> event : key.pollEvents()) {
                    Path filePath = Paths.get(DIRECTORY).resolve(event.context().toString());

                    if (filePath.toString().toLowerCase().endsWith(".xlsx")) {
                        try {
                            log.info("Chegou arquivo");
                            saveMailingDatabaseUseCase.execute(copyToTempAndRead(filePath.toFile()));
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    }
                }

                key.reset();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private InputStream copyToTempAndRead(File originalFile) throws IOException {
        Path tempFile = Files.createTempFile("copy_", ".xlsx");
        Files.copy(originalFile.toPath(), tempFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

        return Files.newInputStream(tempFile);
    }
}
