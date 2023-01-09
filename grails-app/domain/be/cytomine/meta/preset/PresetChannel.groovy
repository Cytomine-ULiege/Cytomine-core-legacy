package be.cytomine.meta.preset

/*
 * Copyright (c) 2009-2022. Authors: see NOTICE file.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import be.cytomine.CytomineDomain
import be.cytomine.Exception.CytomineException
import be.cytomine.image.ImageInstance
import be.cytomine.utils.JSONUtils

class PresetChannel extends CytomineDomain implements Serializable {

    ImageInstance image
    Preset preset

    Double gamma
    Integer channel
    Integer min
    Integer max
    Boolean inverted
    Boolean intMinMax
    Boolean logScale
    Boolean visible
    String color

    static constraints = {
        gamma(nullable: true)
        channel(nullable: true)
        min(nullable: true)
        max(nullable: true)
        inverted(nullable: true)
        intMinMax(nullable: true)
        logScale(nullable: true)
        visible(nullable: true)
        color(nullable: true)
    }

    static PresetChannel insertDataIntoDomain(def json, def domain = new PresetChannel()) throws CytomineException {
        domain.id = JSONUtils.getJSONAttrLong(json, 'id', null)
        domain.created = JSONUtils.getJSONAttrDate(json, 'created')
        domain.updated = JSONUtils.getJSONAttrDate(json, 'updated')
        domain.deleted = JSONUtils.getJSONAttrDate(json, 'deleted')

        domain.image = JSONUtils.getJSONAttrDomain(json, 'image', new ImageInstance(), true)
        domain.preset = JSONUtils.getJSONAttrDomain(json, 'preset', new Preset(), true)

        domain.gamma = JSONUtils.getJSONAttrDouble(json, 'gamma', null)
        domain.channel = JSONUtils.getJSONAttrInteger(json, 'channel', null)
        domain.min = JSONUtils.getJSONAttrInteger(json, 'min', null)
        domain.max = JSONUtils.getJSONAttrInteger(json, 'max', null)
        domain.inverted = JSONUtils.getJSONAttrBoolean(json, 'inverted', null)
        domain.intMinMax = JSONUtils.getJSONAttrBoolean(json, 'intMinMax', null)
        domain.logScale = JSONUtils.getJSONAttrBoolean(json, 'logScale', null)
        domain.visible = JSONUtils.getJSONAttrBoolean(json, 'visible', null)
        domain.color = JSONUtils.getJSONAttrStr(json, 'color', false)

        return domain
    }

    static def getDataFromDomain(PresetChannel pc) {
        def returnArray = CytomineDomain.getDataFromDomain(pc)

        returnArray['image'] = pc.image.id
        returnArray['preset'] = pc.preset.id

        returnArray['gamma'] = pc.gamma
        returnArray['channel'] = pc.channel
        returnArray['min'] = pc.min
        returnArray['max'] = pc.max
        returnArray['inverted'] = pc.inverted
        returnArray['intMinMax'] = pc.intMinMax
        returnArray['logScale'] = pc.logScale
        returnArray['visible'] = pc.visible
        returnArray['color'] = pc.color

        return returnArray
    }

    CytomineDomain container() {
        return preset.container()
    }
}
