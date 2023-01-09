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
import be.cytomine.security.User
import be.cytomine.utils.JSONUtils

class PresetLayer extends CytomineDomain implements Serializable {

    ImageInstance image
    Preset preset
    User user

    Double opacity
    Boolean drawOn
    Boolean visible

    static constraints = {
        opacity(nullable: true)
        drawOn(nullable: true)
        visible(nullable: true)
    }

    static PresetLayer insertDataIntoDomain(def json, def domain = new PresetLayer()) throws CytomineException {
        domain.id = JSONUtils.getJSONAttrLong(json, 'id', null)
        domain.created = JSONUtils.getJSONAttrDate(json, 'created')
        domain.updated = JSONUtils.getJSONAttrDate(json, 'updated')
        domain.deleted = JSONUtils.getJSONAttrDate(json, 'deleted')

        domain.image = JSONUtils.getJSONAttrDomain(json, 'image', new ImageInstance(), true)
        domain.preset = JSONUtils.getJSONAttrDomain(json, 'preset', new Preset(), true)
        domain.user = JSONUtils.getJSONAttrDomain(json, 'user', new User(), true)

        domain.opacity = JSONUtils.getJSONAttrDouble(json, 'opacity', null)
        domain.drawOn = JSONUtils.getJSONAttrBoolean(json, 'drawOn', null)
        domain.visible = JSONUtils.getJSONAttrBoolean(json, 'visible', null)

        return domain
    }

    static def getDataFromDomain(PresetLayer pl) {
        def returnArray = CytomineDomain.getDataFromDomain(pl)

        returnArray['image'] = pl.image.id
        returnArray['preset'] = pl.preset.id
        returnArray['user'] = pl.user.id

        returnArray['opacity'] = pl.opacity
        returnArray['drawOn'] = pl.drawOn
        returnArray['visible'] = pl.visible

        return returnArray
    }

    CytomineDomain container() {
        return preset.container()
    }
}
