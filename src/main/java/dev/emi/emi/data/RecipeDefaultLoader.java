package dev.emi.emi.data;

import com.google.gson.*;
import dev.emi.emi.EmiPort;
import dev.emi.emi.bom.BoM;
import dev.emi.emi.runtime.EmiLog;
import shims.java.net.minecraft.util.JsonHelper;
import net.minecraft.client.resources.Resource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.resources.ResourceManager;
import net.minecraft.client.resources.ResourceManagerReloadListener;

import java.io.InputStreamReader;
import java.util.List;
import java.util.Map;

public class RecipeDefaultLoader implements EmiResourceReloadListener, ResourceManagerReloadListener {
	public static final ResourceLocation ID = new ResourceLocation("emi:recipe_defaults", false);
	private static final Gson GSON = new Gson();
//	public static List<ResourceLocation> addedDefaults = new ArrayList<>();
//	public static List<ResourceLocation> resolutions = new ArrayList<>();
//	public static List<ResourceLocation> tags = new ArrayList<>();
	
	@Override
	public void onResourceManagerReload(ResourceManager manager) {
		RecipeDefaults defaults = new RecipeDefaults();
		try {
			for (Resource resource : (List<Resource>) manager.getAllResources(new ResourceLocation("emi", "recipe/defaults/defaults.json"))) {
				InputStreamReader reader = new InputStreamReader(EmiPort.getInputStream(resource));
				JsonObject json = JsonHelper.deserialize(GSON, reader, JsonObject.class);
				loadDefaults(defaults, json);
			}
		} catch (Exception e) {
			EmiLog.error("Error loading recipe default file", e);
		}
		BoM.setDefaults(defaults);
	}
	
	public static void loadDefaults(RecipeDefaults defaults, JsonObject json) {
		if (JsonHelper.getBoolean(json, "replace", false)) {
			defaults.clear();
		}
		JsonArray disabled = JsonHelper.getArray(json, "disabled", new JsonArray());
		for (JsonElement el : disabled) {
			ResourceLocation id = new ResourceLocation(el.getAsString(), false);
			defaults.remove(id);
		}
		JsonArray added = JsonHelper.getArray(json, "added", new JsonArray());
		if (JsonHelper.hasArray(json, "recipes")) {
			added.addAll(JsonHelper.getArray(json, "recipes"));
		}
		for (JsonElement el : added) {
			ResourceLocation id = new ResourceLocation(el.getAsString(), false);
			defaults.add(id);
		}
		JsonObject resolutions = JsonHelper.getObject(json, "resolutions", new JsonObject());
		for (String key : resolutions.entrySet().stream().map(Map.Entry::getKey).toList()) {
			ResourceLocation id = new ResourceLocation(key, false);
			if (JsonHelper.hasArray(resolutions, key)) {
				defaults.add(id, JsonHelper.getArray(resolutions, key));
			}
		}
		JsonObject addedTags = JsonHelper.getObject(json, "tags", new JsonObject());
		for (String key : addedTags.entrySet().stream().map(Map.Entry::getKey).toList()) {
			defaults.addTag(new JsonPrimitive(key), addedTags.get(key));
		}
	}
	
	@Override
	public ResourceLocation getEmiId() {
		return ID;
	}
}
