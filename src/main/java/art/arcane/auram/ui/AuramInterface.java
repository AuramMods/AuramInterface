package art.arcane.auram.ui;

import art.arcane.auram.books.BookLibraryNetwork;
import art.arcane.auram.books.BookNetwork;
import net.minecraftforge.fml.common.Mod;

@Mod(AuramInterface.MODID)
public final class AuramInterface {
    public static final String MODID = "auraminterface";
    public static final String NAMESPACE = "auram";

    public AuramInterface() {
        BookNetwork.register();
        BookLibraryNetwork.register();
    }
}
