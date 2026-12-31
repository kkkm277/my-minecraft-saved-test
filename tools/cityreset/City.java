package city;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerLevel;

@Mod("cityreset")
public class City {
    public City() {
        NeoForge.EVENT_BUS.addListener(this::register);
    }
    void register(RegisterCommandsEvent event) {
        var root = Commands.literal("cityreset").requires(s -> s.hasPermission(2));
        for (String action : new String[]{"seal","check","restore"}) {
            root.then(Commands.literal(action).executes(ctx -> run(ctx.getSource(),action)));
        }
        event.getDispatcher().register(root);
    }
    int deny(CommandSourceStack source, String reason) {
        source.sendFailure(Component.literal("CITY_LOCKED "+reason));
        return 0;
    }
    boolean valid(ServerLevel level, BlockPos origin, boolean strict) {
        for (var p : BlockPos.betweenClosed(origin,origin.offset(1,3,7))) {
            var state=level.getBlockState(p);
            if (level.getBlockEntity(p)!=null) return false;
            if (state.is(p.getY()==origin.getY()?Blocks.WHITE_CONCRETE:Blocks.AIR)) continue;
            if (strict || !(state.is(Blocks.AIR)||state.is(Blocks.WHITE_CONCRETE)||state.is(Blocks.DIRT))) return false;
        }
        return true;
    }
    int run(CommandSourceStack source,String action) {
        var server=source.getServer();
        var level=server.overworld();
        var origin=new BlockPos(2,76,181);
        if (source.getLevel()!=level || !BlockPos.containing(source.getPosition()).equals(origin))
            return deny(source,"position");
        if (!level.hasChunkAt(origin)) return deny(source,"unloaded");
        if (!level.getEntities((net.minecraft.world.entity.Entity)null,new AABB(2,76,181,4,80,189).inflate(1)).isEmpty())
            return deny(source,"occupied");
        if (server.getPlayerList().getPlayers().stream().anyMatch(p -> p.getTags().contains("city_race")))
            return deny(source,"participants");
        var folder=server.getWorldPath(LevelResource.ROOT).resolve("generated/citynight/structures");
        var manager=server.getStructureManager();
        try {
            var pieces=new StructureTemplate[2];
            if (action.equals("seal")) {
                if (!valid(level,origin,true)) return deny(source,"baseline");
                Files.createDirectories(folder);
                Files.createFile(folder.resolve("sealed.lock"));
                for (int i=0;i<2;i++) {
                    var id=ResourceLocation.fromNamespaceAndPath("citynight","floor"+i);
                    if (manager.get(id).isPresent()) return deny(source,"exists");
                    var template=manager.getOrCreate(id);
                    template.fillFromWorld(level,origin.offset(0,0,i*4),new BlockPos(2,4,4),false,null);
                    if (!manager.save(id)) return deny(source,"save");
                }
                Files.createFile(folder.resolve("ready"));
            }
            if (!Files.exists(folder.resolve("ready"))) return deny(source,"missing");
            for (int i=0;i<2;i++) {
                var file=folder.resolve("floor"+i+".nbt");
                if (Files.size(file)>65536) return deny(source,"size");
                var tag=net.minecraft.nbt.NbtIo.readCompressed(file,net.minecraft.nbt.NbtAccounter.create(1048576));
                var template=new StructureTemplate();
                template.load(level.holderLookup(net.minecraft.core.registries.Registries.BLOCK),tag);
                if (!template.getSize().equals(new net.minecraft.core.Vec3i(2,4,4)) || !tag.getList("entities",10).isEmpty()) return deny(source,"shape");
                var blocks=tag.getList("blocks",10);
                var palette=tag.getList("palette",10);
                var seen=new java.util.HashSet<String>();
                for(int j=0;j<blocks.size();j++){
                    var entry=blocks.getCompound(j);
                    var pos=entry.getList("pos",3);
                    if(pos.size()!=3 || pos.getInt(0)<0 || pos.getInt(0)>1 || pos.getInt(1)<0 || pos.getInt(1)>3 || pos.getInt(2)<0 || pos.getInt(2)>3 || entry.contains("nbt")) return deny(source,"bounds");
                    String expected=pos.getInt(1)==0?"minecraft:white_concrete":"minecraft:air";
                    if(!seen.add(pos.toString()) || !palette.getCompound(entry.getInt("state")).getString("Name").equals(expected)) return deny(source,"palette");
                }
                if(seen.size()!=32 || tag.contains("palettes")) return deny(source,"incomplete");
                pieces[i]=template;
            }
            if(!valid(level,origin,false)) return deny(source,"foreign");
            if(action.equals("restore")){
                for(int i=0;i<2;i++){
                    var start=origin.offset(0,0,i*4);
                    if(!pieces[i].placeInWorld(level,start,start,new StructurePlaceSettings().setIgnoreEntities(true),level.random,2)) return deny(source,"partial");
                }
                if(!valid(level,origin,true)) return deny(source,"verify");
            }
            source.sendSuccess(()->Component.literal("CITY_OK "+action),false);
            return 1;
        } catch(Exception e) {
            return deny(source,e.getClass().getSimpleName());
        }
    }
}
