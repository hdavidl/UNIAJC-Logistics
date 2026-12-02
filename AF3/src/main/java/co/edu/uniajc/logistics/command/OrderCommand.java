package co.edu.uniajc.logistics.command;

public interface OrderCommand {
    void execute();
    void undo();
}
