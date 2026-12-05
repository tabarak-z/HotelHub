package command;
public final class CheckOutCommand extends ActionCommand{
    public CheckOutCommand(Runnable execute,Runnable undo){
        super(execute,undo);}
}
