package command;
public final class CancelBookingCommand extends ActionCommand{
    public CancelBookingCommand(Runnable execute,Runnable undo){
        super(execute,undo);}
}
