package com.simibubi.create.foundation.data;

import com.simibubi.create.foundation.registrate.AbstractRegistrate;

public class CreateRegistrate extends AbstractRegistrate<CreateRegistrate> {

	protected CreateRegistrate(String modid) {
		super(modid);
	}

	public static CreateRegistrate create(String modid) {
		return new CreateRegistrate(modid);
	}

}
