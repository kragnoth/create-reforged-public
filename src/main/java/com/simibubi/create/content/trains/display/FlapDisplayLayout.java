package com.simibubi.create.content.trains.display;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class FlapDisplayLayout {

	List<FlapDisplaySection> sections;
	String layoutKey;

	public FlapDisplayLayout(int maxCharCount) {
		loadDefault(maxCharCount);
	}

	public void loadDefault(int maxCharCount) {
		configure("Default", Arrays
			.asList(new FlapDisplaySection(maxCharCount * FlapDisplaySection.MONOSPACE, "alphabet", false, false)));
	}

	public boolean isLayout(String key) {
		return layoutKey.equals(key);
	}

	public void configure(String layoutKey, List<FlapDisplaySection> sections) {
		this.layoutKey = layoutKey;
		this.sections = sections;
	}

	public void write(ValueOutput tag) {
		tag.putString("Key", layoutKey);
		ValueOutput.ValueOutputList list = tag.childrenList("Sections");
		for (FlapDisplaySection section : sections)
			section.write(list.addChild());
	}

	public void read(ValueInput tag) {
		String prevKey = layoutKey;
		layoutKey = tag.getStringOr("Key", prevKey);
		List<ValueInput> sectionTags = tag.childrenListOrEmpty("Sections")
			.stream()
			.toList();
		if (sectionTags.isEmpty())
			return;

		if (!prevKey.equals(layoutKey) || sections.size() != sectionTags.size()) {
			List<FlapDisplaySection> loaded = new ArrayList<>();
			for (ValueInput sectionTag : sectionTags)
				loaded.add(FlapDisplaySection.load(sectionTag));
			sections = loaded;
			return;
		}

		for (int i = 0; i < sections.size(); i++)
			sections.get(i)
				.update(sectionTags.get(i));
	}

	public List<FlapDisplaySection> getSections() {
		return sections;
	}

}
