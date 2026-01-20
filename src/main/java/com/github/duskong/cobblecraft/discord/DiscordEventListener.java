package com.github.duskong.cobblecraft.discord;

import com.github.duskong.cobblecraft.CobblecraftServer;
import com.github.duskong.cobblecraft.Global;
import com.github.duskong.cobblecraft.discord.linking.LinkData;
import com.github.duskong.cobblecraft.utils.Utils;
import com.mojang.authlib.GameProfile;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.label.Label;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.components.textinput.TextInput;
import net.dv8tion.jda.api.components.textinput.TextInputStyle;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.modals.Modal;
import net.minecraft.server.players.UserWhiteList;
import net.minecraft.server.players.UserWhiteListEntry;
import org.jetbrains.annotations.NotNull;

import java.time.OffsetDateTime;

public class DiscordEventListener extends ListenerAdapter {

    private final Discord discord;

    public DiscordEventListener(Discord discord) {
        this.discord = discord;
    }

    public Guild getGuild() { return this.discord.getGuild(); }

    public void onSlashCommandInteraction(@NotNull SlashCommandInteractionEvent event) {
        if(!this.getGuild().equals(event.getGuild())) return;
        if(!event.getMember().isOwner()) return;

        switch (event.getName()) {
            case "embed" -> {
                event.reply("Create").setEphemeral(true).queue();

                EmbedBuilder builder = new EmbedBuilder();
                builder.setTitle("ホワイトリスト申請");
                builder.setDescription("申請ボタンを押した後、Minecraft内の名前を入力してください\nhttps://www.minecraft.net/ja-jp/msaprofile/mygames\nURLに飛んでプロフィール名から確認出来ます。");
                builder.setImage("https://cdn.discordapp.com/attachments/1326425078703067187/1327452079249162240/e05880df659c1c08.png?ex=67831d96&is=6781cc16&hm=86796ca5969c6c4355fd5825eef8aac923a61cac4f1f0ff2476e96a11a4d5220&");
                event.getChannel().sendMessageEmbeds(builder.build())
                        .addComponents(ActionRow.of(Button.primary("cobblecraft.add.whitelist", "申請")))
                        .queue();
            }
        }
    }

    public void onButtonInteraction(ButtonInteractionEvent event) {
        switch(event.getComponentId()) {
            case "cobblecraft.add.whitelist" -> {
                if(event.getMember().getRoles().stream()
                        .map(Role::getId)
                        .anyMatch(id -> id.equals(Global.CONFIG.roles.whitelist))
                ) {
                    event.reply("既にホワリスロールが付与されています。")
                            .setEphemeral(true)
                            .queue();
                    return;
                }

                TextInput name = TextInput.create("minecraft.name", TextInputStyle.SHORT)
                        .setPlaceholder("Steve")
                        .build();

                Modal modal = Modal.create("cobblecraft.modal.add.whitelist", "ホワイトリスト申請")
                        .addComponents(
                                TextDisplay.of(
                                        """
                                        **Minecraft内での名前を入力してください**
                                        
                                        
                                        """
                                ),
                                Label.of(
                                        "Name",
                                        TextInput.create("minecraft.name", TextInputStyle.SHORT)
                                                .setPlaceholder("Steve")
                                                .build()
                                )
                        )
                        .build();

                event.replyModal(modal).queue();
            }
        }
    }

    public void onModalInteraction(ModalInteractionEvent event) {
        switch (event.getModalId()) {
            case "cobblecraft.modal.add.whitelist" -> {
                String name = event.getValue("minecraft.name").getAsString();

                GameProfile profile = Utils.getGameProfile(name);
                if (profile == null) {
                    event.reply(name + "は見つかりませんでした。\nもう一度確認したうえで入力してください。").setEphemeral(true).queue();
                    return;
                }

                UserWhiteList whitelist = Global.SERVER.getPlayerList().getWhiteList();
                whitelist.add(new UserWhiteListEntry(profile));
                Member member = event.getMember();
                this.getGuild().addRoleToMember(
                        member,
                        this.getGuild().getRoleById(Global.CONFIG.roles.whitelist)
                ).queue();

                event.reply("**" + name + "** でホワイトリスト追加しました").setEphemeral(true).queue();

                EmbedBuilder builder = new EmbedBuilder();
                builder.setAuthor(
                        name,
                        "https://api.mojang.com/users/profiles/minecraft/" + profile.getName(),
                        "https://mc-heads.net/avatar/" + profile.getId()
                );
                builder.setTitle("情報");
                builder.setDescription("");
                builder.addField("Discord", member.getAsMention(), true);
                builder.addBlankField(true);
                builder.addField("Minecraft", name, true);
                builder.setThumbnail("https://mc-heads.net/body/" + profile.getId());
                builder.setTimestamp(OffsetDateTime.now());

                //CobblecraftServer.INSTANCE.getDataBase().add(new LinkData(profile.getId(), member.getId()));

                this.getGuild().getChannelById(TextChannel.class, Global.CONFIG.channels.playerlist)
                        .sendMessageEmbeds(builder.build())
                        .addComponents(
                                ActionRow.of(
                                        Button.primary("cobblecraft.minecraft.kick/" + name, "キック"),
                                        Button.primary("cobblecraft.remove.whitelist/" + name, "ホワリス剥奪"),
                                        Button.primary("cobblecraft.minecraft.ban/" + name, "Ban")
                                ),
                                ActionRow.of(
                                        Button.danger("cobblecraft.discord.block/" + member.getId(), "ブロック"),
                                        Button.danger("cobblecraft.discord.ban/" + member.getId(), "Discord Ban")
                                )
                        )
                        .queue();
            }
        }
    }
}
