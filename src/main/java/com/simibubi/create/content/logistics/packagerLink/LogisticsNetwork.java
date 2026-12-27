package com.simibubi.create.content.logistics.packagerLink;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.Create;

import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;

public class LogisticsNetwork {

	public static final Codec<LogisticsNetwork> CODEC = RecordCodecBuilder.create(i -> i.group(
		UUIDUtil.CODEC.fieldOf("Id").forGetter(n -> n.id),
		RequestPromiseQueue.CODEC.fieldOf("Promises").forGetter(n -> n.panelPromises),
		Codec.list(GlobalPos.CODEC).<Set<GlobalPos>>xmap(Sets::newHashSet, Lists::newArrayList).fieldOf("Links")
			.forGetter(n -> n.totalLinks),
		UUIDUtil.CODEC.optionalFieldOf("Owner").forGetter(n -> Optional.ofNullable(n.owner)),
		Codec.BOOL.optionalFieldOf("Locked", false).forGetter(n -> n.locked)
	).apply(i, LogisticsNetwork::new));

	public UUID id;
	public RequestPromiseQueue panelPromises;

	public Set<GlobalPos> totalLinks;
	public Set<GlobalPos> loadedLinks;

	@Nullable
	public UUID owner;
	public boolean locked;

	public LogisticsNetwork(UUID networkId) {
		id = networkId;
		panelPromises = new RequestPromiseQueue(Create.LOGISTICS::markDirty);
		totalLinks = new HashSet<>();
		loadedLinks = new HashSet<>();
		owner = null;
		locked = false;
	}

	@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
	private LogisticsNetwork(UUID networkId, RequestPromiseQueue promises, Set<GlobalPos> links, Optional<UUID> owner,
		boolean locked) {
		id = networkId;
		panelPromises = promises;
		panelPromises.setOnChanged(Create.LOGISTICS::markDirty);
		totalLinks = links;
		loadedLinks = new HashSet<>();
		this.owner = owner.orElse(null);
		this.locked = locked;
	}

}
