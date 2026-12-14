package space.ajcool.westerospaths.core.backup.progress;

/**
 * Kind of backup operation represented by an active job.
 */
public enum OperationKind {
    /**
     * Exporting current WesterosPaths data to disk.
     */
    BACKUP,

    /**
     * Importing WesterosPaths data from disk into the server.
     */
    RESTORE
}
