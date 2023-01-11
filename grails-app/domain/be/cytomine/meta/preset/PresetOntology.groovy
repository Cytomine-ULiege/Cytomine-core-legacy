package be.cytomine.meta.preset

/*
 * Copyright (c) 2009-2023. Authors: see NOTICE file.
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
import be.cytomine.ontology.Term
import be.cytomine.utils.JSONUtils

class PresetOntology extends CytomineDomain implements Serializable {

    ImageInstance image
    Preset preset
    Term term

    Double opacity
    Boolean visible

    static constraints = {
        opacity(nullable: true)
        visible(nullable: true)
    }

    static PresetOntology insertDataIntoDomain(def json, def domain = new PresetOntology()) throws CytomineException {
        domain.id = JSONUtils.getJSONAttrLong(json, 'id', null)
        domain.created = JSONUtils.getJSONAttrDate(json, 'created')
        domain.updated = JSONUtils.getJSONAttrDate(json, 'updated')
        domain.deleted = JSONUtils.getJSONAttrDate(json, 'deleted')

        domain.image = JSONUtils.getJSONAttrDomain(json, 'image', new ImageInstance(), true)
        domain.preset = JSONUtils.getJSONAttrDomain(json, 'preset', new Preset(), true)
        domain.term = JSONUtils.getJSONAttrDomain(json, 'term', new Term(), true)

        domain.opacity = JSONUtils.getJSONAttrDouble(json, 'opacity', null)
        domain.visible = JSONUtils.getJSONAttrBoolean(json, 'visible', null)


        return domain
    }

    static def getDataFromDomain(PresetOntology po) {
        def returnArray = CytomineDomain.getDataFromDomain(po)

        returnArray['image'] = po.image.id
        returnArray['preset'] = po.preset.id
        returnArray['term'] = po.term.id

        returnArray['opacity'] = po.opacity
        returnArray['visible'] = po.visible

        return returnArray
    }

    CytomineDomain container() {
        return preset.container()
    }
}
